package ui;
import java.util.Scanner;
public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int chon = -1;
        while (chon != 0) {
            System.out.println("\n=== HE THONG DAT VE XEM PHIM ===");
            System.out.println("1. Xem so do ghe trong");
            System.out.println("2. Dat ve");
            System.out.println("3. Huy ve");
            System.out.println("4. Tra cuu ve theo ma");
            System.out.println("0. Thoat");
            System.out.print("Chon chuc nang: ");
            String nhap = sc.nextLine().trim();
            try {
                chon = Integer.parseInt(nhap);
            } catch (NumberFormatException e) {
                System.out.println("Vui long nhap so!");
                continue;
            }
            switch (chon) {
                case 1:
                    System.out.println("Dang mo so do ghe...");
                    break;
                case 2:
                    System.out.println("Dang dat ve...");
                    break;
                case 3:
                    System.out.println("Dang huy ve...");
                    break;
                case 4:
                    System.out.println("Dang tra cuu ve...");
                    break;
                case 0:
                    System.out.println("Xin chao va hen gap lai quy khach!");
                    break;
                default:
                    System.out.println("Lua chon khong hop le!");
            }
        }
        sc.close();
    }
}
