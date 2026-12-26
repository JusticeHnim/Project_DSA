package service;

import model.Room;
import model.Ticket;
import model.WaitingRequest;

import java.util.ArrayList;

public class CinemaSystem {
    private final ArrayList<Room> rooms = new ArrayList<>();
    private final BookingService bookingService = new BookingService();
    private final WaitlistService waitlistService = new WaitlistService(bookingService);

    public void addRoom(Room room) {
        if (room != null && getRoom(room.getId()) == null) {
            rooms.add(room);
        }
    }

    public Room getRoom(String roomId) {
        if (roomId == null) return null;
        for (Room r : rooms) {
            if (r.getId().equalsIgnoreCase(roomId.trim())) {
                return r;
            }
        }
        return null;
    }

    public ArrayList<Room> getAllRooms() {
        return rooms;
    }

    public Ticket bookTickets(String roomId, String customer, String phone, int k) {
        Room room = getRoom(roomId);
        if (room == null) {
            throw new IllegalArgumentException("Không tìm thấy phòng: " + roomId);
        }

        Ticket ticket = bookingService.book(room, customer, phone, k);
        if (ticket != null) {
            return ticket;
        }

        waitlistService.register(room, customer, phone, k);
        return null;
    }

    public boolean cancelTicket(String ticketId) {
        Ticket ticket = bookingService.lookup(ticketId);
        if (ticket == null) {
            return false;
        }

        Room room = getRoom(ticket.getRoomId());
        boolean cancelled = bookingService.cancel(ticketId);

        if (cancelled && room != null) {
            waitlistService.processAfterCancel(room);
        }
        return cancelled;
    }

    public Ticket lookup(String ticketId) {
        return bookingService.lookup(ticketId);
    }

    public ArrayList<WaitingRequest> getWaitlist(String roomId) {
        return waitlistService.list(roomId);
    }

    public BookingService getBookingService() {
        return bookingService;
    }

    public WaitlistService getWaitlistService() {
        return waitlistService;
    }
}
