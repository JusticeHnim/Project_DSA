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
            throw new IllegalArgumentException("So ve phai tu 1 den " + MAX_SEATS);
        }
        if (room == null) {
            throw new IllegalArgumentException("Phong khong duoc null");
        }
        if (!Ticket.isValidText(customer) || !Ticket.isValidText(phone)) {
            throw new IllegalArgumentException("Ten va SDT khong duoc rong hoac chua dau ;");
        }

        int[] pos = new SeatFinder(room).findBestSeats(k);   //int[] gom 2 phan tu {hang, cot bat dau} hoac null (cua thanh vien A)
        if (pos == null) {
            return null;
        }
        int row = pos[0];
        int col = pos[1];

        rememberRoom(room);
        room.occupy(row, col, k);                   // 1) khoa k ghe tren Room
        Ticket t = new Ticket(Ticket.nextCode(), customer, phone, room.getId(), row, col, k);
        tickets.put(t.getId(), t);                  // 2) luu ve vao bang bam
        return t;
    }

    //F3: Huy ve
    public boolean cancel(String ticketId) {
        Ticket t = tickets.get(cleanCode(ticketId));
        if (t == null) {
            return false;
        }
        Room room = findRoom(t.getRoomId());
        if (room == null) {
            throw new IllegalStateException("Khong biet phong " + t.getRoomId() + " cua ve " + t.getId());
        }
        room.release(t.getRow(), t.getStartCol(), t.getK());
        tickets.remove(t.getId());
        return true;
    }

    //F4: Tra cuu ve theo ma
    // Tra ve ve co ma nay, hoac null neu khong co. Chap nhan chu thuong va khoang trang thua.
    public Ticket lookup(String ticketId) {
        return tickets.get(cleanCode(ticketId));
    }

    // Bo khoang trang hai dau va doi thanh chu hoa: " ve000001 " -> "VE000001"
    private String cleanCode(String code) {
        if (code == null) {
            return null;
        }
        return code.trim().toUpperCase();
    }

    //Quan ly phong da gap
    private Room findRoom(String roomId) {
        for (Room r : rooms) {
            if (r.getId().equals(roomId)) {
                return r;
            }
        }
        return null;
    }

    // Ghi nho phong. Neu da co phong cung ma thi thay bang doi tuong moi nhat
    // (phong co the duoc dung lai khi nap file, khong duoc giu doi tuong cu).
    private void rememberRoom(Room room) {
        for (int i = 0; i < rooms.size(); i++) {
            if (rooms.get(i).getId().equals(room.getId())) {
                rooms.set(i, room);
                return;
            }
        }
        rooms.add(room);
    }

    //Ho tro luu / nap file (cho FileManager cua D)
    public void restoreTicket(Ticket t, Room room) {
        if (tickets.containsKey(t.getId())) {
            throw new IllegalArgumentException("Trung ma ve: " + t.getId());
        }
        if (t.getK() < 1 || t.getRow() < 0 || t.getStartCol() < 0
                || t.getRow() >= room.getRows() || t.getEndCol() >= room.getCols()) {
            throw new IllegalArgumentException("Ve " + t.getId() + " nam ngoai so do phong " + room.getId());
        }
        // Kiem tra xong moi thay doi trang thai, de ve sai khong de lai dau vet
        rememberRoom(room);
        Ticket.syncCounter(t.getId());
        for (int c = t.getStartCol(); c <= t.getEndCol(); c++) {
            if (room.isFree(t.getRow(), c)) {
                room.occupy(t.getRow(), c, 1);
            }
        }
        tickets.put(t.getId(), t);
    }

    // Xoa het ve va dat lai bo dem ma ve 0 (dung truoc khi nap lai tu file). Khong dung den so do ghe.
    public void clearTickets() {
        tickets.clear();
        Ticket.resetCounter(0);
    }

    // Tat ca ve, theo thu tu ma tang dan (ma duoc cap lan luot 1, 2, 3, ... nen chi can tra tung so)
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
