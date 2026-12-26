package model;

public class WaitingRequest{
    private final String  reqId, customer, phone, roomId;
    private final int k;
    private static int counter = 0;

    public static String makeCode(int n){
        String s = String.valueOf(n);
        while(s.length() < 6){
            s = "0" + s;
        }
        return "WQ" + s;
    }
    public static String nextCode(){
        counter++;
        return makeCode(counter);
    }
    public static void resetCounter(int n){
        counter = n;
    }
    public static void syncCounter(String tmp){
        int n = Integer.parseInt(tmp.substring(2));
        if (n > counter){
            counter = n;
        }
    }
    public WaitingRequest(String reqId, String customer, String phone, String roomId, int k) {
        if (!Ticket.isValidText(customer) || !Ticket.isValidText(phone)){
            throw new IllegalArgumentException("Tên và SĐT không được rỗng hoặc chứa dấu ;");
        }
        this.reqId = reqId;
        this.customer = customer.trim();
        this.phone = phone.trim();
        this.roomId = roomId;
        this.k = k;
    }

    public String getReqId() {
        return reqId;
    }

    public String getCustomer() {
        return customer;
    }

    public String getPhone() {
        return phone;
    }

    public String getRoomId() {
        return roomId;
    }

    public int getK() {
        return k;
    }

    public String toFileLine(){
        return reqId + ";" + customer + ";" + phone + ";" + roomId + ";" + k;
    }


}