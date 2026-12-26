package test;

import ds.MyHashTable;
import ds.MyQueue;
import model.Room;
import model.Ticket;
import model.WaitingRequest;
import service.BookingService;
import service.SeatFinder;
import service.WaitlistService;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.function.Supplier;

/**
 * Đo thực nghiệm cho Đề tài 10.
 * Chạy: java -cp out test.Benchmark [thư_mục_dữ_liệu] [file_csv]
 * Mỗi phép đo: khởi động 3 lần không tính, đo 5 lần, lấy trung vị.
 * Cột thoi_gian_ms là thời gian của MỘT thao tác (find, get, cancel)
 * hoặc của CẢ LÔ (queue: enqueue hết rồi dequeue hết).
 */
public class Benchmark {
    private static final int WARMUP = 3;
    private static final int RUNS = 5;

    private static Path dataDir;
    private static PrintWriter csv;
    private static long sink; // dùng kết quả để JIT không bỏ mất đoạn code cần đo

    public static void main(String[] args) throws IOException {
        dataDir = Path.of(args.length > 0 ? args[0] : "DeTai10_DuLieu");
        Path out = Path.of(args.length > 1 ? args[1] : "benchmark.csv");
        if (!Files.isDirectory(dataDir)) {
            System.err.println("Không thấy thư mục dữ liệu: " + dataDir.toAbsolutePath());
            return;
        }
        try (PrintWriter w = new PrintWriter(Files.newBufferedWriter(out, StandardCharsets.UTF_8))) {
            csv = w;
            csv.println("module,n,tham_so,thoi_gian_ms");
            benchSeatFinder();
            benchLookup();
            benchQueue();
            benchWaitlist();
        }
        System.out.println("Đã ghi " + out.toAbsolutePath() + " (sink=" + sink + ")");
    }

    // ---------- A: SeatFinder.findBest ----------
    private static void benchSeatFinder() throws IOException {
        int[] queries = read("A/A_findBest_queries.txt").stream()
                .mapToInt(s -> Integer.parseInt(s.trim())).toArray();
        for (int size : new int[]{10, 30, 100}) {
            for (int fill : new int[]{0, 50, 90}) {
                Room room = loadRoom("A/A_room_" + size + "x" + size + "_fill" + fill + ".txt");
                double ns = measure(() -> () -> {
                    for (int k : queries) {
                        int[] pos = SeatFinder.findBest(room, k);
                        sink += pos == null ? 0 : pos[0] + 1;
                    }
                });
                report("findBest", size + "x" + size, "fill" + fill, ns / queries.length);
            }
        }
    }

    // ---------- B: tra cứu vé ----------
    private static void benchLookup() throws IOException {
        for (int n : new int[]{1_000, 10_000, 100_000}) {
            MyHashTable<Ticket> table = new MyHashTable<>();
            HashMap<String, Ticket> javaMap = new HashMap<>();
            Ticket[] array = new Ticket[n];
            BookingService booking = new BookingService();
            MyHashTable<Room> rooms = new MyHashTable<>();

            int i = 0;
            for (String line : read("B/B_tickets_" + n + ".txt")) {
                Ticket t = Ticket.fromFileLine(line);
                array[i++] = t;
                table.put(t.getId(), t);
                javaMap.put(t.getId(), t);
                Room room = rooms.get(t.getRoomId());
                if (room == null) {
                    room = new Room(t.getRoomId(), t.getRoomId(), "Bench", 30, 30);
                    rooms.put(t.getRoomId(), room);
                }
                booking.restoreTicket(t, room);
            }

            List<String> lookups = read("B/B_lookup_" + n + ".txt");
            for (String kind : new String[]{"HIT", "MISS"}) {
                String[] keys = lookups.stream()
                        .filter(s -> s.endsWith(";" + kind))
                        .map(s -> s.split(";")[0])
                        .toArray(String[]::new);
                int repeat = 200; // một lượt get quá ngắn, phải lặp mới đo được
                int ops = repeat * keys.length;

                report("MyHashTable.get", n, kind, measure(() -> () -> {
                    for (int r = 0; r < repeat; r++)
                        for (String k : keys) sink += table.get(k) == null ? 0 : 1;
                }) / ops);

                report("HashMap.get", n, kind, measure(() -> () -> {
                    for (int r = 0; r < repeat; r++)
                        for (String k : keys) sink += javaMap.get(k) == null ? 0 : 1;
                }) / ops);

                report("BookingService.lookup", n, kind, measure(() -> () -> {
                    for (int r = 0; r < repeat; r++)
                        for (String k : keys) sink += booking.lookup(k) == null ? 0 : 1;
                }) / ops);

                report("linearSearch", n, kind, measure(() -> () -> {
                    for (String k : keys) {
                        for (Ticket t : array) {
                            if (t.getId().equals(k)) {
                                sink++;
                                break;
                            }
                        }
                    }
                }) / keys.length);
            }
            System.out.printf(Locale.US,
                    "  n=%d: capacity=%d, loadFactor=%.3f, collisions=%d, maxChain=%d%n",
                    n, table.capacity(), table.loadFactor(),
                    table.collisionCount(), table.maxChainLength());
        }
    }

    // ---------- C: hàng đợi ----------
    private static void benchQueue() throws IOException {
        for (int n : new int[]{100_000, 1_000_000}) {
            WaitingRequest[] requests = read("C/C_queue_" + n + ".txt").stream()
                    .map(s -> s.split(";"))
                    .map(p -> new WaitingRequest(p[0], "Khach", "0900000000", "R01",
                            Integer.parseInt(p[1])))
                    .toArray(WaitingRequest[]::new);

            report("MyQueue", n, "enqueue+dequeue", measure(() -> () -> {
                MyQueue<WaitingRequest> q = new MyQueue<>();
                for (WaitingRequest r : requests) q.enqueue(r);
                while (!q.isEmpty()) sink += q.dequeue().getK();
            }));

            report("ArrayDeque", n, "enqueue+dequeue", measure(() -> () -> {
                ArrayDeque<WaitingRequest> q = new ArrayDeque<>();
                for (WaitingRequest r : requests) q.add(r);
                while (!q.isEmpty()) sink += q.poll().getK();
            }));
        }
    }

    // ---------- C: processAfterCancel ----------
    private static void benchWaitlist() throws IOException {
        List<Ticket> tickets = new ArrayList<>();
        for (String line : read("C/C_process_tickets_30x30.txt")) {
            tickets.add(Ticket.fromFileLine(line));
        }
        for (int size : new int[]{10, 100, 1000}) {
            List<String> waiting = read("C/C_process_waitlist_" + size + ".txt");
            // thieu_ghe: chỉ trống 3 ghế. phan_manh: đủ tổng ghế nhưng không liền nhau.
            for (String mode : new String[]{"thieu_ghe", "phan_manh"}) {
                double ns = measure(() -> {
                    // Phần dựng dữ liệu nằm ngoài thời gian đo
                    Ticket.resetCounter(0);
                    BookingService booking = new BookingService();
                    WaitlistService service = new WaitlistService(booking);
                    Room room = new Room("R01", "Phong", "Bench", 30, 30);
                    for (Ticket t : tickets) booking.restoreTicket(t, room);
                    for (String line : waiting) {
                        String[] p = line.split(";");
                        service.restoreRequest(new WaitingRequest(p[0], p[1], p[2], p[3],
                                Integer.parseInt(p[4])));
                    }
                    if (mode.equals("phan_manh")) {
                        for (int r = 0; r < 30; r++) room.release(r, (r % 3) * 3, 1);
                    }
                    return () -> {
                        booking.cancel("VE000155");
                        sink += service.processAfterCancel(room).size();
                    };
                });
                report("processAfterCancel", size, mode, ns);
            }
        }
    }

    // ---------- Tiện ích ----------

    /** setup chuẩn bị dữ liệu (không bấm giờ) và trả về đoạn code cần đo. Kết quả: nanô giây. */
    private static double measure(Supplier<Runnable> setup) {
        double[] times = new double[RUNS];
        for (int i = 0; i < WARMUP + RUNS; i++) {
            Runnable job = setup.get();
            long start = System.nanoTime();
            job.run();
            long end = System.nanoTime();
            if (i >= WARMUP) times[i - WARMUP] = end - start;
        }
        Arrays.sort(times);
        return times[RUNS / 2];
    }

    private static void report(String module, Object n, String param, double ns) {
        String line = String.format(Locale.US, "%s,%s,%s,%.7f", module, n, param, ns / 1e6);
        csv.println(line);
        System.out.println(line);
    }

    private static List<String> read(String file) throws IOException {
        List<String> lines = new ArrayList<>();
        for (String s : Files.readAllLines(dataDir.resolve(file), StandardCharsets.UTF_8)) {
            if (!s.isBlank() && !s.startsWith("#")) lines.add(s);
        }
        return lines;
    }

    private static Room loadRoom(String file) throws IOException {
        List<String> lines = read(file);
        String[] size = lines.get(0).split(";");
        int rows = Integer.parseInt(size[0]);
        int cols = Integer.parseInt(size[1]);
        char[][] grid = new char[rows][];
        for (int r = 0; r < rows; r++) grid[r] = lines.get(r + 1).toCharArray();
        return new Room(rows, cols, grid);
    }
}
