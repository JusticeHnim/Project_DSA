package service;

import ds.MyHashTable;
import ds.MyQueue;
import model.Room;
import model.Ticket;
import model.WaitingRequest;

import java.util.ArrayList;

public class WaitlistService{
    private MyHashTable<MyQueue<WaitingRequest>> queues = new MyHashTable<>();
    private BookingService booking;
    public WaitlistService (BookingService booking){
        this.booking = booking;
    }
    public int register(Room room,String customer, String phone, int k) {
        if (k < 1 || k > BookingService.MAX_SEATS) {
            throw new IllegalArgumentException("Số vé phải từ 1 đến " + BookingService.MAX_SEATS);
        }
        MyQueue<WaitingRequest> roomQueue = queues.get(room.getId());
        if (roomQueue == null) {
            roomQueue = new MyQueue<>();
            queues.put(room.getId(), roomQueue);
        }
        WaitingRequest request = new WaitingRequest(WaitingRequest.nextCode(), customer, phone, room.getId(), k);
        roomQueue.enqueue(request);
        return roomQueue.size();
    }
    public void restoreRequest(WaitingRequest request){
        WaitingRequest.syncCounter(request.getReqId());
        MyQueue<WaitingRequest> roomQueue = queues.get(request.getRoomId());
        if (roomQueue == null){
            roomQueue = new MyQueue<>();
            queues.put(request.getRoomId(),roomQueue);
        }
        roomQueue.enqueue(request);
    }
    public ArrayList<Ticket> processAfterCancel(Room room){
        ArrayList <Ticket> newTickets = new ArrayList<>();
        MyQueue<WaitingRequest> roomQueue = queues.get(room.getId());
        if(roomQueue == null){
            return newTickets;
        }
        int count = roomQueue.size();
        for(int i = 0; i < count; i++){
            WaitingRequest request = roomQueue.dequeue();
            Ticket ticket = booking.book(room, request.getCustomer(), request.getPhone(),request.getK());
            if(ticket != null){
                newTickets.add(ticket);
            }
            else{
                roomQueue.enqueue(request);
            }
        }
        return newTickets;
    }
    public ArrayList<WaitingRequest> list(String roomId){
        MyQueue<WaitingRequest> roomQueue = queues.get(roomId);
        if(roomQueue == null){
            return new ArrayList<>();
        }
        return roomQueue.toList();
    }





}