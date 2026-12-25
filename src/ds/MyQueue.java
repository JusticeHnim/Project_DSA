package ds;
import java.util.ArrayList;

public class MyQueue <T> {
    private Object[] data = new Object[8];
    private int front = 0;
    private int size = 0;

    public int size() {
        return size;
    }
    public boolean isEmpty(){
        if (size == 0){
            return true;
        }
        return false;
    }

    public void enqueue(T x) {
        if (size == data.length) {
            grow();
        }
        int tmp = (front + size) % data.length;
        data[tmp] = x;
        size++;
    }

    public T peek(){
        if (isEmpty())
            return null;
        return (T) data[front];
    }

    private void grow(){
        Object[] tmp = new Object[data.length * 2];
        for (int i = 0; i < size; i++){
            tmp[i] = data[(front + i) % data.length];
        }
        data = tmp;
        front = 0;
    }

    public T dequeue(){
        if (isEmpty())
            return null;
        T tmp = (T) data[front];
        data[front] = null;
        front = (front + 1) % data.length;
        size -= 1;
        return tmp;
    }
    public ArrayList<T> toList(){
        ArrayList<T> list = new ArrayList<>();
        for (int i = 0; i < size; i++){
            list.add((T) data[(front + i) % data.length]);
        }
        return list;
    }

}