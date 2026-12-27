package ds;
import java.util.ArrayList;

public class MyHashTable<V> {

// Một nút trong danh sách của mỗi ô
    private static class Node {
        String key;
        Object value;   
        Node next;

        Node(String key, Object value, Node next) {
            this.key = key;
            this.value = value;
            this.next = next;
        }
    }

    private Node[] table = new Node[16]; // các ô, ban đầu 16 ô
    private int size = 0; // số cặp (khóa, giá trị) đang lưu
    private int collisions = 0; // số lần va chạm khi put (để thống kê)
    private int rehashCount = 0; // số lần đã gấp đôi bảng (để thống kê)

    // Hàm băm: tính chỉ số ô cho khóa, trong khoảng [0, m)
    private int indexOf(String key, int m) {
        int h = 0;
        for (int i = 0; i < key.length(); i++) {
            h = h * 31 + key.charAt(i); //Nhờ nhân dồn h * 31 trước khi cộng ký tự mới, vị trí của mỗi ký tự đều có trọng số riêng(tránh các chuỗi đảo bị va chạm ví dụ "AB" và "BA".
        }
        return Math.floorMod(h, m);
    }

    // Tìm nút chứa khóa; không có thì trả về null. Dùng chung cho put, get, containsKey.
    private Node findNode(String key) {
        int i = indexOf(key, table.length);
        for (Node n = table[i]; n != null; n = n.next) {
            if (n.key.equals(key)) {
                return n;
            }
        }
        return null;
    }

    // Thêm (khóa, giá trị). Nếu khóa đã có thì thay giá trị mới.
    public void put(String key, V value) {
        if (key == null) {
            throw new IllegalArgumentException("Khóa không được null");
        }
        Node n = findNode(key);
        if (n != null) {
            n.value = value;  // khóa đã có: chỉ cập nhật
            return;
        }

        // Khóa mới: chèn vào đầu danh sách của ô i
        int i = indexOf(key, table.length);
        if (table[i] != null) {
            collisions++;  // ô đã có khóa khác: va chạm
        }
        table[i] = new Node(key, value, table[i]);
        size++;

        if ((double) size / table.length > 0.75) {
            rehash();
        }
    }

     // Tìm giá trị theo khóa. Không có thì trả về null.
    @SuppressWarnings("unchecked")
    public V get(String key) {
        if (key == null) {
            return null;
        }
        Node n = findNode(key);
        if (n == null) {
            return null;
        }
        return (V) n.value;
    }

    public boolean containsKey(String key) {
        return key != null && findNode(key) != null;
    }

     // Xóa theo khóa. Trả về true nếu có xóa, false nếu không có khóa này (không gây lỗi).
    public boolean remove(String key) {
        if (key == null) {
            return false;
        }
        int i = indexOf(key, table.length);
        Node prev = null; // nút đứng trước n
        Node n = table[i];
        while (n != null) {
            if (n.key.equals(key)) {
                if (prev == null) {
                    table[i] = n.next; // xóa nút đầu danh sách
                } else {
                    prev.next = n.next; // xóa nút giữa hoặc cuối
                }
                size--;
                return true;
            }
            prev = n;
            n = n.next;
        }
        return false;
    }

    // Gấp đôi số ô rồi đặt lại từng nút vào ô mới (vì chỉ số phụ thuộc số ô)
    private void rehash() {
        Node[] old = table;
        table = new Node[old.length * 2];
        for (int i = 0; i < old.length; i++) {
            Node n = old[i];
            while (n != null) {
                Node next = n.next;  // lưu nút kế trước khi đổi con trỏ
                int j = indexOf(n.key, table.length); // tính lại chỉ số ô cho khóa với table mới
                n.next = table[j];
                table[j] = n;
                n = next; // thứ tự của các nút ở mỗi ô đang bị đảo ngược so với ban đầu và điều này hoàn toàn không ảnh hưởng
            }
        }
        rehashCount++;
    }

    public int size() {
        return size;
    }

    public void clear() {
        table = new Node[16];
        size = 0;
        collisions = 0;
        rehashCount = 0;
    }

    // Danh sách tất cả giá trị (thứ tự không xác định)
    @SuppressWarnings("unchecked")
    public ArrayList<V> values() {
        ArrayList<V> result = new ArrayList<>();
        for (int i = 0; i < table.length; i++) {
            for (Node n = table[i]; n != null; n = n.next) {
                result.add((V) n.value);
            }
        }
        return result;
    }
                                            // ----- Thống kê cho báo cáo -----
    
    // Tổng số lần put khóa mới mà ô đã có sẵn khóa khác
    public int collisionCount() {
        return collisions;
    }

    // Độ dài danh sách liên kết dài nhất hiện tại
    public int maxChainLength() {
        int max = 0;
        for (int i = 0; i < table.length; i++) {
            int len = 0;
            for (Node n = table[i]; n != null; n = n.next) {
                len++;
            }
            if (len > max) {
                max = len;
            }
        }
        return max;
    }

    // Số ô của mảng
    public int capacity() {
        return table.length;
    }

    // Hệ số tải α = size / số ô
    public double loadFactor() {
        return (double) size / table.length;
    }

     // Số lần đã gấp đôi bảng
    public int rehashCount() {
        return rehashCount;
    }
}
