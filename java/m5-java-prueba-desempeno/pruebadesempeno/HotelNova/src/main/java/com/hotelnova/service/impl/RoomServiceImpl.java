package com.hotelnova.service.impl;

import com.hotelnova.dao.RoomDAO;
import com.hotelnova.exception.DuplicateRoomNumberException;
import com.hotelnova.model.entity.Room;
import com.hotelnova.model.enums.RoomStatus;
import com.hotelnova.service.RoomService;
import com.hotelnova.util.AppLogger;

import java.util.List;
import java.util.Optional;
import java.util.logging.Logger;

public class RoomServiceImpl implements RoomService {

    private static final Logger LOG = AppLogger.get();
    private final RoomDAO roomDAO;

    public RoomServiceImpl(RoomDAO roomDAO) {
        this.roomDAO = roomDAO;
    }

    @Override
    public Room createRoom(Room room) {
        if (roomDAO.existsByRoomNumber(room.getRoomNumber())) {
            throw new DuplicateRoomNumberException(room.getRoomNumber());
        }
        room.setStatus(RoomStatus.AVAILABLE);
        Room saved = roomDAO.save(room);
        LOG.info("Room created: " + saved.getRoomNumber());
        return saved;
    }

    @Override
    public boolean updateRoom(Room room) {
        // If room number changed, check it's not taken by another room
        Optional<Room> existing = roomDAO.findByRoomNumber(room.getRoomNumber());
        if (existing.isPresent() && existing.get().getId() != room.getId()) {
            throw new DuplicateRoomNumberException(room.getRoomNumber());
        }
        return roomDAO.update(room);
    }

    @Override
    public boolean deleteRoom(int id) {
        return roomDAO.deleteById(id);
    }

    @Override
    public Optional<Room> findById(int id) {
        return roomDAO.findById(id);
    }

    @Override
    public List<Room> findAll() {
        return roomDAO.findAll();
    }

    @Override
    public List<Room> findAvailable() {
        return roomDAO.findByStatus(RoomStatus.AVAILABLE);
    }
}
