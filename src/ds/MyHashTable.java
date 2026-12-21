package ds;

import java.util.ArrayList;

public class MyHashTable<V> {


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

    private Node[] table = new Node[16];
    private int size = 0;
    private int collisions = 0;
    private int rehashCount = 0;

    private int indexOf(String key, int m) {
        int h = 0;
        for (int i = 0; i < key.length(); i++) {
            h = h * 31 + key.charAt(i);
        }
        return Math.floorMod(h, m);
    }

    private Node findNode(String key) {
        int i = indexOf(key, table.length);
        for (Node n = table[i]; n != null; n = n.next) {
            if (n.key.equals(key)) {
                return n;
            }
        }
        return null;
    }

    public void put(String key, V value) {
        if (key == null) {
            throw new IllegalArgumentException("Khóa không được null");
        }
        Node n = findNode(key);
        if (n != null) {
            n.value = value;
            return;
        }

        int i = indexOf(key, table.length);
        if (table[i] != null) {
            collisions++;
        }
        table[i] = new Node(key, value, table[i]);
        size++;

        if ((double) size / table.length > 0.75) {
            rehash();
        }
    }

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

    public boolean remove(String key) {
        if (key == null) {
            return false;
        }
        int i = indexOf(key, table.length);
        Node prev = null;
        Node n = table[i];
        while (n != null) {
            if (n.key.equals(key)) {
                if (prev == null) {
                    table[i] = n.next;
                } else {
                    prev.next = n.next;
                }
                size--;
                return true;
            }
            prev = n;
            n = n.next;
        }
        return false;
    }

    private void rehash() {
        Node[] old = table;
        table = new Node[old.length * 2];
        for (int i = 0; i < old.length; i++) {
            Node n = old[i];
            while (n != null) {
                Node next = n.next;
                int j = indexOf(n.key, table.length);
                n.next = table[j];
                table[j] = n;
                n = next;
            }
        }
        rehashCount++;
    }

    public int size() {
        return size;
    }

    // Xóa hết (đặt lại như mới tạo)
    public void clear() {
        table = new Node[16];
        size = 0;
        collisions = 0;
        rehashCount = 0;
    }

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

    public int collisionCount() {
        return collisions;
    }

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

    public int capacity() {
        return table.length;
    }

    public double loadFactor() {
        return (double) size / table.length;
    }

    public int rehashCount() {
        return rehashCount;
    }
}
