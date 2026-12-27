package ui;

import model.Room;
import model.Ticket;
import model.WaitingRequest;
import service.CinemaSystem;

import java.io.IOException;
import java.io.PrintStream;
import java.io.UnsupportedEncodingException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final CinemaSystem cinema = new CinemaSystem();
    private static final Scanner sc = new Scanner(System.in, "UTF-8");

    public static void main(String[] args) throws IOException {
        setUtf8Output();
        loadData();
        while (true) {
            System.out.println("\nHE THONG DAT VE XEM PHIM");
            System.out.println("1. Xem so do ghe trong");
            System.out.println("2. Dat ve");
            System.out.println("3. Huy ve");
            System.out.println("4. Tra cuu ve theo ma");
            System.out.println("5. Xem danh sach cho");
            System.out.println("6. Luu");
            System.out.println("0. Thoat");
            String chon = ask("Chon chuc nang: ");
            try {
                switch (chon) {
                    case "1": showRoom(); break;
                    case "2": book(); break;
                    case "3": cancel(); break;
                    case "4": lookup(); break;
                    case "5": showWaitlist(); break;
                    case "6": saveData(); break;
                    case "0":
                        saveData();
                        System.out.println("Xin chao va hen gap lai quy khach!");
                        return;
                    default: System.out.println("Lua chon khong hop le!");
                }
            } catch (NumberFormatException e) {
                System.out.println("Vui long nhap so!");
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Loi: " + e.getMessage());
            }
        }
    }

    private static void setUtf8Output() throws UnsupportedEncodingException {
        System.setOut(new PrintStream(System.out, true, "UTF-8"));
    }

    private static String ask(String prompt) {
        System.out.print(prompt);
        return sc.hasNextLine() ? sc.nextLine().trim() : "0";
    }

    private static List<String[]> read(String name) throws IOException {
        Path path = Paths.get("data", name);
        if (!Files.exists(path)) {
            System.out.println("Khong thay file " + path.toAbsolutePath());
            return new ArrayList<>();
        }
        List<String[]> rows = new ArrayList<>();
        for (String line : Files.readAllLines(path, StandardCharsets.UTF_8)) {
            line = line.replace("\uFEFF", "").trim();
            if (!line.isEmpty() && !line.startsWith("#")) rows.add(line.split(";"));
        }
        return rows;
    }

    // Ghi phong, ve, hang cho xuong 3 file trong thu muc data
    private static void saveData() throws IOException {
        List<String> rooms = new ArrayList<>();
        List<String> tickets = new ArrayList<>();
        List<String> waitlist = new ArrayList<>();
        for (Room r : cinema.getAllRooms()) {
            rooms.add(r.getId() + ";" + r.getName() + ";" + r.getMovie() + ";" + r.getRows() + ";" + r.getCols());
            for (WaitingRequest w : cinema.getWaitlist(r.getId())) waitlist.add(w.toFileLine());
        }
        for (Ticket t : cinema.getBookingService().getAllTickets()) tickets.add(t.toFileLine());
        Files.createDirectories(Paths.get("data"));
        Files.write(Paths.get("data", "rooms.txt"), rooms, StandardCharsets.UTF_8);
        Files.write(Paths.get("data", "tickets.txt"), tickets, StandardCharsets.UTF_8);
        Files.write(Paths.get("data", "waitlist.txt"), waitlist, StandardCharsets.UTF_8);
        System.out.println("Da luu du lieu.");
    }

    private static void loadData() throws IOException {
        for (String[] p : read("rooms.txt")) {
            cinema.addRoom(new Room(p[0], p[1], p[2], Integer.parseInt(p[3]), Integer.parseInt(p[4])));
        }
        for (String[] p : read("tickets.txt")) {
            Ticket t = Ticket.fromFileLine(String.join(";", p));
            cinema.getBookingService().restoreTicket(t, cinema.getRoom(t.getRoomId()));
        }
        for (String[] p : read("waitlist.txt")) {
            cinema.getWaitlistService().restoreRequest(
                    new WaitingRequest(p[0], p[1], p[2], p[3], Integer.parseInt(p[4])));
        }
    }

    private static Room askRoom() {
        for (Room r : cinema.getAllRooms()) {
            System.out.println("  " + r.getId() + " - " + r.getName() + " - " + r.getMovie()
                    + " (con " + r.freeCount() + " ghe)");
        }
        String id = ask("Ma phong: ");
        Room room = cinema.getRoom(id);
        if (room == null) throw new IllegalArgumentException("Khong tim thay phong: " + id);
        return room;
    }

    private static void printMap(Room room) {
        System.out.println("\n('.' = trong, 'X' = da dat)");
        String[] lines = room.render().split("\n");
        for (int i = 0; i < lines.length; i++) {
            System.out.printf("Hang %2d  %s%n", i + 1, String.join(" ", lines[i].split("")));
        }
    }

    private static void showRoom() {
        printMap(askRoom());
    }

    private static void book() {
        Room room = askRoom();
        String name = ask("Ten khach: ");
        String phone = ask("So dien thoai: ");
        int k = Integer.parseInt(ask("So ve (1-10): "));
        Ticket t = cinema.bookTickets(room.getId(), name, phone, k);
        if (t == null) {
            System.out.println("Khong du " + k + " ghe lien nhau. Ban dung thu "
                    + cinema.getWaitlist(room.getId()).size() + " trong danh sach cho.");
        } else {
            System.out.println("Dat ve thanh cong: " + t);
            printMap(room);
        }
    }

    private static void cancel() {
        String id = ask("Ma ve: ");
        List<String> before = new ArrayList<>();
        for (Ticket t : cinema.getBookingService().getAllTickets()) before.add(t.getId());
        if (!cinema.cancelTicket(id)) {
            System.out.println("Khong tim thay ve " + id);
            return;
        }
        System.out.println("Da huy ve " + id.toUpperCase());
        for (Ticket t : cinema.getBookingService().getAllTickets()) {
            if (!before.contains(t.getId())) System.out.println("Tu danh sach cho: " + t);
        }
    }

    private static void lookup() {
        Ticket t = cinema.lookup(ask("Ma ve: "));
        System.out.println(t == null ? "Khong tim thay ve." : t.toString());
    }

    private static void showWaitlist() {
        Room room = askRoom();
        List<WaitingRequest> list = cinema.getWaitlist(room.getId());
        if (list.isEmpty()) System.out.println("Danh sach cho trong.");
        for (WaitingRequest w : list) {
            System.out.println(w.getReqId() + " | " + w.getCustomer() + " | " + w.getK() + " ve");
        }
    }
}
