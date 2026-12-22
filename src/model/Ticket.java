package model;

public class Ticket {
    private static int counter = 0;

    public static String makeCode(int n) {
        String s = String.valueOf(n);
        while (s.length() < 6) {
            s = "0" + s;
        }
        return "VE" + s;
    }

    public static int numberOf(String code) {
        return Integer.parseInt(code.substring(2));
    }

    public static String nextCode() {
        counter++;
        return makeCode(counter);
    }

    public static int getCounter() {
        return counter;
    }

    public static void resetCounter(int n) {
        counter = n;
    }

    public static void syncCounter(String code) {
        int n = numberOf(code);
        if (n > counter) {
            counter = n;
        }
    }

    public static boolean isValidText(String s) {
        return s != null && !s.trim().isEmpty() && s.indexOf(';') < 0 && s.indexOf('\n') < 0;
    }

    private final String id;
    private final String customer;
    private final String phone;
    private final String roomId;
    private final int row;
    private final int startCol;
    private final int k;

    public Ticket(String id, String customer, String phone,
                  String roomId, int row, int startCol, int k) {
        if (!isValidText(customer) || !isValidText(phone)) {
            throw new IllegalArgumentException("Tên và SĐT không được rỗng hoặc chứa dấu ;");
        }
        this.id = id;
        this.customer = customer.trim();
        this.phone = phone.trim();
        this.roomId = roomId;
        this.row = row;
        this.startCol = startCol;
        this.k = k;
    }

    public String getId()       { return id; }
    public String getCustomer() { return customer; }
    public String getPhone()    { return phone; }
    public String getRoomId()   { return roomId; }
    public int getRow()         { return row; }
    public int getStartCol()    { return startCol; }
    public int getK()           { return k; }

    public int getEndCol() {
        return startCol + k - 1;
    }

    public String toFileLine() {
        return id + ";" + customer + ";" + phone + ";" + roomId + ";"
                + row + ";" + startCol + ";" + k;
    }

    public static Ticket fromFileLine(String line) {
        String[] p = line.split(";");
        if (p.length != 7) {
            throw new IllegalArgumentException("Dòng vé phải có 7 trường: " + line);
        }
        return new Ticket(p[0], p[1], p[2], p[3],
                Integer.parseInt(p[4]), Integer.parseInt(p[5]), Integer.parseInt(p[6]));
    }

    @Override
    public String toString() {
        return id + " | " + customer + " | " + phone + " | Phòng " + roomId
                + " | Hàng " + (row + 1) + ", ghế " + (startCol + 1) + "-" + (getEndCol() + 1)
                + " (" + k + " vé)";
    }
}
