package com.hotelnova.model.entity;

import com.hotelnova.model.enums.BookingStatus;

import java.time.LocalDate;

public class Booking {

    private int           id;
    private int           roomId;
    private int           guestId;
    private int           userId;
    private LocalDate     checkIn;
    private LocalDate     checkOut;
    private BookingStatus status;
    private double        totalCost;

    // Convenience references (not persisted separately, loaded via JOIN)
    private Room  room;
    private Guest guest;

    public Booking() {}

    public Booking(int id, int roomId, int guestId, int userId,
                   LocalDate checkIn, LocalDate checkOut,
                   BookingStatus status, double totalCost) {
        this.id        = id;
        this.roomId    = roomId;
        this.guestId   = guestId;
        this.userId    = userId;
        this.checkIn   = checkIn;
        this.checkOut  = checkOut;
        this.status    = status;
        this.totalCost = totalCost;
    }

    // ── Getters ──────────────────────────────────────────────────
    public int           getId()        { return id; }
    public int           getRoomId()    { return roomId; }
    public int           getGuestId()   { return guestId; }
    public int           getUserId()    { return userId; }
    public LocalDate     getCheckIn()   { return checkIn; }
    public LocalDate     getCheckOut()  { return checkOut; }
    public BookingStatus getStatus()    { return status; }
    public double        getTotalCost() { return totalCost; }
    public Room          getRoom()      { return room; }
    public Guest         getGuest()     { return guest; }

    // ── Setters ──────────────────────────────────────────────────
    public void setId(int id)                       { this.id        = id; }
    public void setRoomId(int roomId)               { this.roomId    = roomId; }
    public void setGuestId(int guestId)             { this.guestId   = guestId; }
    public void setUserId(int userId)               { this.userId    = userId; }
    public void setCheckIn(LocalDate checkIn)       { this.checkIn   = checkIn; }
    public void setCheckOut(LocalDate checkOut)     { this.checkOut  = checkOut; }
    public void setStatus(BookingStatus status)     { this.status    = status; }
    public void setTotalCost(double totalCost)      { this.totalCost = totalCost; }
    public void setRoom(Room room)                  { this.room      = room; }
    public void setGuest(Guest guest)               { this.guest     = guest; }

    @Override
    public String toString() {
        return String.format(
                "Booking{id=%d, roomId=%d, guestId=%d, in=%s, out=%s, status=%s, total=%.2f}",
                id, roomId, guestId, checkIn, checkOut, status, totalCost);
    }
}
