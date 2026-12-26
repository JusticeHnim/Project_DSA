package model;

import java.util.Arrays;

public class Room {
    private String id;
    protected String name;
    protected String movie;
    protected int rows;
    protected int cols;
    protected char[][] grid;
    protected int emptySeat;

    public String getId() { return this.id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return this.name; }
    public void setName(String name) { this.name = name; }
    public String getMovie() { return this.movie; }
    public void setMovie(String movie) { this.movie = movie; }
    public int getRows() { return this.rows; }
    public int getCols() { return this.cols; }
    public int freeCount() { return this.emptySeat; }

    public Room(String id, String name, String movie, int rows, int cols) {
        if (rows <= 0 || cols <= 0) throw new IllegalArgumentException("Gia tri khong hop le");
        this.id = id;
        this.name = name;
        this.movie = movie;
        this.rows = rows;
        this.cols = cols;
        this.grid = new char[rows][cols];
        for (int r = 0; r < rows; r++) {
            Arrays.fill(this.grid[r], '.');
        }
        this.emptySeat = rows * cols;
    }

    public Room(int rows, int cols, char[][] seat) {
        if (rows <= 0 || cols <= 0 || seat == null || seat.length != rows) {
            throw new IllegalArgumentException("Du lieu so do khong hop le");
        }
        this.id = "DEFAULT";
        this.name = "Default";
        this.movie = "N/A";
        this.rows = rows;
        this.cols = cols;
        this.grid = new char[rows][cols];
        int free = 0;
        for (int r = 0; r < rows; r++) {
            char[] rowStr = seat[r];
            if (rowStr == null || rowStr.length != cols) {
                throw new IllegalArgumentException("So cot khong khop");
            }
            for (int c = 0; c < cols; c++) {
                char ch = rowStr[c];
                if (ch != '.' && ch != 'X') {
                    throw new IllegalArgumentException("Ki tu khong hop le");
                }
                this.grid[r][c] = ch;
                if (ch == '.') free++;
            }
        }
        this.emptySeat = free;
    }

    public boolean isFree(int r, int c) {
        if (this.grid == null || r < 0 || r >= this.rows || c < 0 || c >= this.cols) return false;
        return this.grid[r][c] == '.';
    }

    public void occupy(int r, int c0, int k) {
        if (this.grid == null || r < 0 || r >= this.rows || c0 < 0 || k <= 0 || c0 + k > this.cols) {
            throw new IllegalArgumentException("Gia tri khong hop le");
        }
        for (int c = c0; c < c0 + k; c++) {
            if (!isFree(r, c)) throw new IllegalStateException("Khong du ghe de dat!");
        }
        for (int c = c0; c < c0 + k; c++) {
            grid[r][c] = 'X';
            this.emptySeat--;
        }
    }

    public void release(int r, int c0, int k) {
        if (this.grid == null || r < 0 || r >= this.rows || c0 < 0 || k <= 0 || c0 + k > this.cols) {
            throw new IllegalArgumentException("Gia tri khong hop le");
        }
        for (int c = c0; c < c0 + k; c++) {
            if (grid[r][c] == 'X') {
                grid[r][c] = '.';
                this.emptySeat++;
            }
        }
    }

    public String render() {
        if (this.grid == null || this.rows <= 0 || this.cols <= 0) {
            throw new IllegalArgumentException("Gia tri khong hop le de xuat!");
        }
        StringBuilder sb = new StringBuilder(this.rows * (this.cols + 1));
        for (int r = 0; r < this.rows; r++) {
            if (r > 0) sb.append('\n');
            for (int c = 0; c < this.cols; c++) {
                sb.append(grid[r][c]);
            }
        }
        return sb.toString();
    }
}
