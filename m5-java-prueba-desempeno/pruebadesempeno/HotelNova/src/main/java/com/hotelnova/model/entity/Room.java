package com.hotelnova.model.entity;

import com.hotelnova.model.enums.RoomStatus;
import com.hotelnova.model.enums.RoomType;

public class Room {

    private int        id;
    private String     roomNumber;
    private RoomType   type;
    private double     pricePerNight;
    private RoomStatus status;
    private String     description;

    public Room() {}

    public Room(int id, String roomNumber, RoomType type,
                double pricePerNight, RoomStatus status, String description) {
        this.id            = id;
        this.roomNumber    = roomNumber;
        this.type          = type;
        this.pricePerNight = pricePerNight;
        this.status        = status;
        this.description   = description;
    }

    // ── Getters ──────────────────────────────────────────────────
    public int        getId()            { return id; }
    public String     getRoomNumber()    { return roomNumber; }
    public RoomType   getType()          { return type; }
    public double     getPricePerNight() { return pricePerNight; }
    public RoomStatus getStatus()        { return status; }
    public String     getDescription()   { return description; }

    // ── Setters ──────────────────────────────────────────────────
    public void setId(int id)                       { this.id            = id; }
    public void setRoomNumber(String roomNumber)    { this.roomNumber    = roomNumber; }
    public void setType(RoomType type)              { this.type          = type; }
    public void setPricePerNight(double price)      { this.pricePerNight = price; }
    public void setStatus(RoomStatus status)        { this.status        = status; }
    public void setDescription(String description)  { this.description   = description; }

    @Override
    public String toString() {
        return String.format("Room{id=%d, number='%s', type=%s, price=%.2f, status=%s}",
                id, roomNumber, type, pricePerNight, status);
    }
}
