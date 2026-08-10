package com.hotelnova.service;

import com.hotelnova.model.entity.Room;
import com.hotelnova.model.enums.RoomStatus;

import java.util.List;
import java.util.Optional;

public interface RoomService {
    /** Validates unique room number before saving. */
    Room    createRoom(Room room);
    boolean updateRoom(Room room);
    boolean deleteRoom(int id);
    Optional<Room> findById(int id);
    List<Room> findAll();
    List<Room> findAvailable();
}
