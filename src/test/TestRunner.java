package test;
import java.util.ArrayList;
import java.util.List;
import io.FileManager;
public class TestRunner {

    public static void main(String[] args) {
        FileManager fm = new FileManager();

        List<String> duLieuMau = new ArrayList<>();
        duLieuMau.add("P01,Phong 1,5,6");
        duLieuMau.add("P02,Phong 2,4,5");

        String duongDan = "data/test_rooms.txt";
        fm.ghiFile(duongDan, duLieuMau);

        List<String> ketQuaDoc = fm.docFile(duongDan);

        if (ketQuaDoc.size() == duLieuMau.size()) {
            System.out.println("Test ghi va doc file: PASS");
        } else {
            System.out.println("Test ghi va doc file: FAIL");
        }

        List<String> fileKhongTonTai = fm.docFile("data/khong_co_file_nay.txt");
        if (fileKhongTonTai.isEmpty()) {
            System.out.println("Test file khong ton tai: PASS");
        } else {
            System.out.println("Test file khong ton tai: FAIL");
        }
    }
}
