package com.hotelnova.dao.impl;

import com.hotelnova.dao.RoomDAO;
import com.hotelnova.db.ConnectionManager;
import com.hotelnova.model.entity.Room;
import com.hotelnova.model.enums.RoomStatus;
import com.hotelnova.model.enums.RoomType;
import com.hotelnova.util.AppLogger;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.logging.Logger;

public class RoomDAOImpl implements RoomDAO {

    private static final Logger LOG = AppLogger.get();
    private final ConnectionManager cm = ConnectionManager.getInstance();

    private static final String INSERT =
            "INSERT INTO rooms (room_number, type, price_per_night, status, description) VALUES (?,?,?,?,?)";
    private static final String UPDATE =
            "UPDATE rooms SET room_number=?, type=?, price_per_night=?, status=?, description=? WHERE id=?";
    private static final String DELETE          = "DELETE FROM rooms WHERE id=?";
    private static final String FIND_BY_ID      = "SELECT * FROM rooms WHERE id=?";
    private static final String FIND_ALL        = "SELECT * FROM rooms";
    private static final String FIND_BY_NUMBER  = "SELECT * FROM rooms WHERE room_number=?";
    private static final String FIND_BY_STATUS  = "SELECT * FROM rooms WHERE status=?";
    private static final String EXISTS_NUMBER   = "SELECT COUNT(*) FROM rooms WHERE room_number=?";

    @Override
    public Room save(Room room) {
        try (Connection conn = cm.getConnection();
             PreparedStatement ps = conn.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, room.getRoomNumber());
            ps.setString(2, room.getType().name());
            ps.setDouble(3, room.getPricePerNight());
            ps.setString(4, room.getStatus().name());
            ps.setString(5, room.getDescription());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) room.setId(keys.getInt(1));
            }
            LOG.info("Room saved: " + room.getRoomNumber());
            return room;
        } catch (SQLException e) {
            LOG.severe("Error saving room: " + e.getMessage());
            throw new RuntimeException("Error al guardar habitación", e);
        }
    }

    @Override
    public Optional<Room> findById(Integer id) {
        try (Connection conn = cm.getConnection();
             PreparedStatement ps = conn.prepareStatement(FIND_BY_ID)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar habitación por ID", e);
        }
    }

    @Override
    public List<Room> findAll() {
        List<Room> list = new ArrayList<>();
        try (Connection conn = cm.getConnection();
             PreparedStatement ps = conn.prepareStatement(FIND_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            throw new RuntimeException("Error al listar habitaciones", e);
        }
        return list;
    }

    @Override
    public boolean update(Room room) {
        try (Connection conn = cm.getConnection();
             PreparedStatement ps = conn.prepareStatement(UPDATE)) {
            ps.setString(1, room.getRoomNumber());
            ps.setString(2, room.getType().name());
            ps.setDouble(3, room.getPricePerNight());
            ps.setString(4, room.getStatus().name());
            ps.setString(5, room.getDescription());
            ps.setInt(6, room.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error al actualizar habitación", e);
        }
    }

    @Override
    public boolean deleteById(Integer id) {
        try (Connection conn = cm.getConnection();
             PreparedStatement ps = conn.prepareStatement(DELETE)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error al eliminar habitación", e);
        }
    }

    @Override
    public Optional<Room> findByRoomNumber(String roomNumber) {
        try (Connection conn = cm.getConnection();
             PreparedStatement ps = conn.prepareStatement(FIND_BY_NUMBER)) {
            ps.setString(1, roomNumber);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar habitación por numero", e);
        }
    }

    @Override
    public List<Room> findByStatus(RoomStatus status) {
        List<Room> list = new ArrayList<>();
        try (Connection conn = cm.getConnection();
             PreparedStatement ps = conn.prepareStatement(FIND_BY_STATUS)) {
            ps.setString(1, status.name());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar habitaciones por estado", e);
        }
        return list;
    }

    @Override
    public boolean existsByRoomNumber(String roomNumber) {
        try (Connection conn = cm.getConnection();
             PreparedStatement ps = conn.prepareStatement(EXISTS_NUMBER)) {
            ps.setString(1, roomNumber);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al verificar numero de habitación", e);
        }
    }

    private Room mapRow(ResultSet rs) throws SQLException {
        return new Room(
                rs.getInt("id"),
                rs.getString("room_number"),
                RoomType.valueOf(rs.getString("type")),
                rs.getDouble("price_per_night"),
                RoomStatus.valueOf(rs.getString("status")),
                rs.getString("description")
        );
    }
}
