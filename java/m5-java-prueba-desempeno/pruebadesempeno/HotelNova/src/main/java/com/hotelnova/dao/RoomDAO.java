package com.hotelnova.dao;

import com.hotelnova.model.entity.Room;
import com.hotelnova.model.enums.RoomStatus;

import java.util.List;
import java.util.Optional;

public interface RoomDAO extends GenericDAO<Room, Integer> {
    Optional<Room> findByRoomNumber(String roomNumber);
    List<Room>     findByStatus(RoomStatus status);
    boolean        existsByRoomNumber(String roomNumber);
}
