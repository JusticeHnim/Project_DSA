package io;
import java.util.ArrayList;
import java.util.List;
public class DataGenerator {
    public static void main(String[] args) {
        FileManager fm = new FileManager();

        List<String> dsPhong = new ArrayList<>();
        dsPhong.add("P01,Phong 1,5,6");
        dsPhong.add("P02,Phong 2,4,5");
        dsPhong.add("P03,Phong 3,6,8");
        fm.ghiFile("data/rooms.txt", dsPhong);

        List<String> dsVe = new ArrayList<>();
        dsVe.add("V001,P01,A1,Nguyen Van A");
        dsVe.add("V002,P01,A2,Tran Thi B");
        dsVe.add("V003,P02,B3,Le Van C");
        fm.ghiFile("data/tickets.txt", dsVe);

        System.out.println("Da tao xong du lieu mau!");
    }
}
