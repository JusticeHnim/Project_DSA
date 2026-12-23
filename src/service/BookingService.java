package service;
import ds.MyHashTable;
import model.Room;
import model.Ticket;

import java.util.ArrayList;

public class BookingService {

    public static final int MAX_SEATS = 10;

    private MyHashTable<Ticket> tickets = new MyHashTable<>();

    private ArrayList<Room> rooms = new ArrayList<>();

    public Ticket book(Room room, String customer, String phone, int k) {
        if (k < 1 || k > MAX_SEATS) {
            throw new IllegalArgumentException("Số vé phải từ 1 đến " + MAX_SEATS);
        }
        if (room == null) {
            throw new IllegalArgumentException("Phòng không được null");
        }
        if (!Ticket.isValidText(customer) || !Ticket.isValidText(phone)) {
            throw new IllegalArgumentException("Tên và SĐT không được rỗng hoặc chứa dấu ;");
        }

        int[] pos = new SeatFinder(room).findBestSeats(k);   //int[] gồm 2 phần tử {hàng, cột bắt đầu} hoặc null (của thành viên A)
        if (pos == null) {
            return null;
        }
        int row = pos[0];
        int col = pos[1];

        rememberRoom(room);
        room.occupy(row, col, k);                   // 1) khóa k ghế trên Room
        Ticket t = new Ticket(Ticket.nextCode(), customer, phone, room.getId(), row, col, k);
        tickets.put(t.getId(), t);                  // 2) lưu vé vào bảng băm
        return t;
    }

    //F3: Hủy vé
    public boolean cancel(String ticketId) {
        Ticket t = tickets.get(cleanCode(ticketId));
        if (t == null) {
            return false;
        }
        Room room = findRoom(t.getRoomId());
        if (room == null) {
            throw new IllegalStateException("Không biết phòng " + t.getRoomId() + " của vé " + t.getId());
        }
        room.release(t.getRow(), t.getStartCol(), t.getK());
        tickets.remove(t.getId());
        return true;
    }

    //F4: Tra cứu vé theo mã
    // Trả về vé có mã này, hoặc null nếu không có. Chấp nhận chữ thường và khoảng trắng thừa.
    public Ticket lookup(String ticketId) {
        return tickets.get(cleanCode(ticketId));
    }

    // Bỏ khoảng trắng hai đầu và đổi thành chữ hoa: " ve000001 " -> "VE000001"
    private String cleanCode(String code) {
        if (code == null) {
            return null;
        }
        return code.trim().toUpperCase();
    }

    //Quản lý phòng đã gặp
    private Room findRoom(String roomId) {
        for (Room r : rooms) {
            if (r.getId().equals(roomId)) {
                return r;
            }
        }
        return null;
    }

    // Ghi nhớ phòng. Nếu đã có phòng cùng mã thì thay bằng đối tượng mới nhất
    // (phòng có thể được dựng lại khi nạp file, không được giữ đối tượng cũ).
    private void rememberRoom(Room room) {
        for (int i = 0; i < rooms.size(); i++) {
            if (rooms.get(i).getId().equals(room.getId())) {
                rooms.set(i, room);
                return;
            }
        }
        rooms.add(room);
    }

    //Hỗ trợ lưu / nạp file (cho FileManager của D)
    public void restoreTicket(Ticket t, Room room) {
        if (tickets.containsKey(t.getId())) {
            throw new IllegalArgumentException("Trùng mã vé: " + t.getId());
        }
        if (t.getK() < 1 || t.getRow() < 0 || t.getStartCol() < 0
                || t.getRow() >= room.getRows() || t.getEndCol() >= room.getCols()) {
            throw new IllegalArgumentException("Vé " + t.getId() + " nằm ngoài sơ đồ phòng " + room.getId());
        }
        // Kiểm tra xong mới thay đổi trạng thái, để vé sai không để lại dấu vết
        rememberRoom(room);
        Ticket.syncCounter(t.getId());
        for (int c = t.getStartCol(); c <= t.getEndCol(); c++) {
            if (room.isFree(t.getRow(), c)) {
                room.occupy(t.getRow(), c, 1);
            }
        }
        tickets.put(t.getId(), t);
    }

    // Xóa hết vé và đặt lại bộ đếm mã về 0 (dùng trước khi nạp lại từ file). Không đụng đến sơ đồ ghế.
    public void clearTickets() {
        tickets.clear();
        Ticket.resetCounter(0);
    }

    // Tất cả vé, theo thứ tự mã tăng dần (mã được cấp lần lượt 1, 2, 3, ... nên chỉ cần tra từng số)
    public ArrayList<Ticket> getAllTickets() {
        ArrayList<Ticket> list = new ArrayList<>();
        for (int i = 1; i <= Ticket.getCounter(); i++) {
            Ticket t = tickets.get(Ticket.makeCode(i));
            if (t != null) {
                list.add(t);
            }
        }
        return list;
    }

    public int ticketCount() {
        return tickets.size();
    }
}
