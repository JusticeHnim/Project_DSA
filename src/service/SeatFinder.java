package service;

import model.Room;

public class SeatFinder{
    private final Room room;
    public long bestScore = Long.MAX_VALUE;
    public int bestRow = -1, bestCol = -1;

    public SeatFinder(Room room){
        if(room == null) throw new IllegalArgumentException("Room khong hop le");
        this.room = room;
    }

    //Tinh score
    public long calculateScore(int r, int x, int k){
        /*Nhan doi len de tranh tam thuc
          Tam cot khi nhan doi: C - 1, Cot khi nhan doi: 2*c ==> Do lech: 2*c - (C-1)
          Tam hang khi nhan doi: R - 1, Hang khi nhan doi: 2*r ==> Do lech hang: 2*r - (R-1)
        */

        //Do lech hang
        long dr = Math.abs(2L*r - (room.getRows() - 1));
        //Do lech cot theo hai dau
        long beginDc = Math.abs(2L*x - (room.getCols() - 1));
        long endDc = Math.abs(2L*(x + k - 1) - (room.getCols() - 1));
        long maxDc = Math.max(beginDc, endDc);

        //Tra score
        return dr*dr + maxDc*maxDc;
    }

    public int findBookedSeat(int r, int x, int k){
        for(int i=x; i<=x+k-1; i++){
            if(!room.isFree(r, i)) return i;
        }
        return -1;
    }

    private void sweepRow(int r, int k) {
        int x = 0;
        while (x + k <= room.getCols()) {
            int b = findBookedSeat(r, x, k);
            if (b == -1) {
                long score = calculateScore(r, x, k);
                if (score < bestScore || (score == bestScore && r > bestRow)) {
                    bestScore = score;
                    bestRow = r;
                    bestCol = x;
                }
                x++; // Luon nhich sang o ke tiep khi cum hien tai trong
            } else {
                x = b + 1; // Nhay coc qua ghe da dat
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

        // Reset ky luc truoc moi lan tim kiem moi
        bestScore = Long.MAX_VALUE;
        bestRow = -1;
        bestCol = -1;

        // Xac dinh cap hang xuat phat o giua rap (dung chung cho ca R chan va R le)
        int downStart = R / 2;
        int upStart = (R % 2 == 0) ? (R / 2 - 1) : (R / 2);

        // Duyet loang dan ra hai phia va cat tia dung som
        for (int d = 0; downStart + d < R || upStart - d >= 0; d++) {
            int rDown = downStart + d;
            if (rDown < R) {
                long dr = 2L * rDown - (R - 1);
                if (dr * dr > bestScore) {
                    break; // Moi hang tu day tro ra deu xa hon ky luc hien tai
                }
                sweepRow(rDown, k);
            }

            int rUp = upStart - d;
            if (rUp >= 0 && rUp != rDown) { // rUp != rDown de khong quet trung hang giua khi R le va d = 0
                long dr = 2L * rUp - (R - 1);
                if (dr * dr > bestScore) {
                    break;
                }
                sweepRow(rUp, k);
            }
        }

        if (bestRow == -1) {
            return null;
        }
        return new int[]{bestRow, bestCol};
    }

    public static int[] findBest(Room room, int k) { return new SeatFinder(room).findBestSeats(k); }
}
