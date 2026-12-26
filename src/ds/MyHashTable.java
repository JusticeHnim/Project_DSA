package ds;
import java.util.ArrayList;

public class MyHashTable<V> {

// Mot nut trong danh sach cua moi o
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

    private Node[] table = new Node[16]; // cac o, ban dau 16 o
    private int size = 0; // so cap (khoa, gia tri) dang luu
    private int collisions = 0; // so lan va cham khi put (de thong ke)
    private int rehashCount = 0; // so lan da gap doi bang (de thong ke)

    // Ham bam: tinh chi so o cho khoa, trong khoang [0, m)
    private int indexOf(String key, int m) {
        int h = 0;
        for (int i = 0; i < key.length(); i++) {
            h = h * 31 + key.charAt(i); // Nho nhan don h * 31 truoc khi cong ky tu moi, vi tri cua moi ky tu deu co trong so rieng (tranh cac chuoi dao bi va cham vi du "AB" va "BA").
        }
        return Math.floorMod(h, m);
    }

    // Tim nut chua khoa; khong co thi tra ve null. Dung chung cho put, get, containsKey.
    private Node findNode(String key) {
        int i = indexOf(key, table.length);
        for (Node n = table[i]; n != null; n = n.next) {
            if (n.key.equals(key)) {
                return n;
            }
        }
        return null;
    }

    // Them (khoa, gia tri). Neu khoa da co thi thay gia tri moi.
    public void put(String key, V value) {
        if (key == null) {
            throw new IllegalArgumentException("Khoa khong duoc null");
        }
        Node n = findNode(key);
        if (n != null) {
            n.value = value;  // khoa da co: chi cap nhat
            return;
        }

        // Khoa moi: chen vao dau danh sach cua o i
        int i = indexOf(key, table.length);
        if (table[i] != null) {
            collisions++;  // o da co khoa khac: va cham
        }
        table[i] = new Node(key, value, table[i]);
        size++;

        if ((double) size / table.length > 0.75) {
            rehash();
        }
    }

     // Tim gia tri theo khoa. Khong co thi tra ve null.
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

     // Xoa theo khoa. Tra ve true neu co xoa, false neu khong co khoa nay (khong gay loi).
    public boolean remove(String key) {
        if (key == null) {
            return false;
        }
        int i = indexOf(key, table.length);
        Node prev = null; // nut dung truoc n
        Node n = table[i];
        while (n != null) {
            if (n.key.equals(key)) {
                if (prev == null) {
                    table[i] = n.next; // xoa nut dau danh sach
                } else {
                    prev.next = n.next; // xoa nut giua hoac cuoi
                }
                size--;
                return true;
            }
            prev = n;
            n = n.next;
        }
        return false;
    }

    // Gap doi so o roi dat lai tung nut vao o moi (vi chi so phu thuoc so o)
    private void rehash() {
        Node[] old = table;
        table = new Node[old.length * 2];
        for (int i = 0; i < old.length; i++) {
            Node n = old[i];
            while (n != null) {
                Node next = n.next;  // luu nut ke truoc khi doi con tro
                int j = indexOf(n.key, table.length); // tinh lai chi so o cho khoa voi table moi
                n.next = table[j];
                table[j] = n;
                n = next; // thu tu cua cac nut o moi o dang bi dao nguoc so voi ban dau va dieu nay hoan toan khong anh huong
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

    // Danh sach tat ca gia tri (thu tu khong xac dinh)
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
                                            // ----- Thong ke cho bao cao -----
    
    // Tong so lan put khoa moi ma o da co san khoa khac
    public int collisionCount() {
        return collisions;
    }

    // Do dai danh sach lien ket dai nhat hien tai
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

    // So o cua mang
    public int capacity() {
        return table.length;
    }

    // He so tai alpha = size / so o
    public double loadFactor() {
        return (double) size / table.length;
    }

     // So lan da gap doi bang
    public int rehashCount() {
        return rehashCount;
    }
}
