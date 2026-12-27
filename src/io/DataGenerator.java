package io;
import java.util.ArrayList;
import java.util.List;
public class DataGenerator {
    public static void main(String[] args) {
        FileManager fm = new FileManager();

        List<String> dsPhong = new ArrayList<>();
        dsPhong.add("P01;Phong 1;Mai;5;6");
        dsPhong.add("P02;Phong 2;Lat Mat 7;4;5");
        dsPhong.add("P03;Phong 3;Nha Ba Nu;6;8");
        fm.ghiFile("data/rooms.txt", dsPhong);

        List<String> dsVe = new ArrayList<>();
        dsVe.add("VE000001;Nguyen Van A;0912345671;P01;0;0;1");
        dsVe.add("VE000002;Tran Thi B;0912345672;P01;0;1;1");
        dsVe.add("VE000003;Le Van C;0912345673;P02;1;2;1");
        fm.ghiFile("data/tickets.txt", dsVe);
        fm.ghiFile("data/waitlist.txt", new ArrayList<>());

        System.out.println("Da tao xong du lieu mau!");
    }
}
