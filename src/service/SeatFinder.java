package service;

import model.Room;

public class SeatFinder {
    private final Room room;
    public long bestScore = Long.MAX_VALUE;
    public int bestRow = -1, bestCol = -1;

    public SeatFinder(Room room) {
        if (room == null) throw new IllegalArgumentException("Room khong hop le");
        this.room = room;
    }

    // Tinh score: binh phuong khoang cach tu tam phong den ghe xa tam nhat cua cum
    public long calculateScore(int r, int x, int k) {
        // Nhan doi toa do de chi tinh tren so nguyen
        long dr = Math.abs(2L * r - (room.getRows() - 1));
        long beginDc = Math.abs(2L * x - (room.getCols() - 1));
        long endDc = Math.abs(2L * (x + k - 1) - (room.getCols() - 1));
        long maxDc = Math.max(beginDc, endDc);
        return dr * dr + maxDc * maxDc;
    }

    private void sweepRow(int r, int k) {
        int run = 0; // so ghe trong lien tiep tinh den cot c
        for (int c = 0; c < room.getCols(); c++) {
            run = room.isFree(r, c) ? run + 1 : 0;
            if (run >= k) {
                int x = c - k + 1; // cum k ghe ket thuc tai cot c
                long score = calculateScore(r, x, k);
                if (score < bestScore || (score == bestScore && r > bestRow)) {
                    bestScore = score;
                    bestRow = r;
                    bestCol = x;
                }
            }
        }
    }

    public int[] findBestSeats(int k) {
        int R = room.getRows();
        int C = room.getCols();

        // Loc som cac truong hop chac chan khong dat duoc
        if (k <= 0 || k > C || room.freeCount() < k) {
            return null;
        }

        // Reset ky luc truoc moi lan tim
        bestScore = Long.MAX_VALUE;
        bestRow = -1;
        bestCol = -1;

        int downStart = R / 2;
        int upStart = (R % 2 == 0) ? (R / 2 - 1) : (R / 2);

        // Quet loang tu giua ra hai phia, cat tia khi hang da qua xa
        for (int d = 0; downStart + d < R || upStart - d >= 0; d++) {
            int rDown = downStart + d;
            if (rDown < R) {
                long dr = 2L * rDown - (R - 1);
                if (dr * dr > bestScore) break;
                sweepRow(rDown, k);
            }

            int rUp = upStart - d;
            if (rUp >= 0 && rUp != rDown) {
                long dr = 2L * rUp - (R - 1);
                if (dr * dr > bestScore) break;
                sweepRow(rUp, k);
            }
        }

        if (bestRow == -1) {
            return null;
        }
        return new int[]{bestRow, bestCol};
    }

    public static int[] findBest(Room room, int k) {
        return new SeatFinder(room).findBestSeats(k);
    }
}
