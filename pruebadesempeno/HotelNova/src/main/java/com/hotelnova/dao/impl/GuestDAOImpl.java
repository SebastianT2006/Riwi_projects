package com.hotelnova.dao.impl;

import com.hotelnova.dao.GuestDAO;
import com.hotelnova.db.ConnectionManager;
import com.hotelnova.model.entity.Guest;
import com.hotelnova.util.AppLogger;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.logging.Logger;

public class GuestDAOImpl implements GuestDAO {

    private static final Logger LOG = AppLogger.get();
    private final ConnectionManager cm = ConnectionManager.getInstance();

    private static final String INSERT =
            "INSERT INTO guests (document_id, first_name, last_name, email, phone, active) VALUES (?,?,?,?,?,?)";
    private static final String UPDATE =
            "UPDATE guests SET document_id=?, first_name=?, last_name=?, email=?, phone=?, active=? WHERE id=?";
    private static final String DELETE         = "DELETE FROM guests WHERE id=?";
    private static final String FIND_BY_ID     = "SELECT * FROM guests WHERE id=?";
    private static final String FIND_ALL       = "SELECT * FROM guests";
    private static final String FIND_BY_DOC    = "SELECT * FROM guests WHERE document_id=?";
    private static final String FIND_ACTIVE    = "SELECT * FROM guests WHERE active=TRUE";

    @Override
    public Guest save(Guest guest) {
        try (Connection conn = cm.getConnection();
             PreparedStatement ps = conn.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, guest.getDocumentId());
            ps.setString(2, guest.getFirstName());
            ps.setString(3, guest.getLastName());
            ps.setString(4, guest.getEmail());
            ps.setString(5, guest.getPhone());
            ps.setBoolean(6, guest.isActive());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) guest.setId(keys.getInt(1));
            }
            LOG.info("Guest saved: " + guest.getFullName());
            return guest;
        } catch (SQLException e) {
            LOG.severe("Error saving guest: " + e.getMessage());
            throw new RuntimeException("Error al guardar huesped", e);
        }
    }

    @Override
    public Optional<Guest> findById(Integer id) {
        try (Connection conn = cm.getConnection();
             PreparedStatement ps = conn.prepareStatement(FIND_BY_ID)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar huesped", e);
        }
    }

    @Override
    public List<Guest> findAll() {
        List<Guest> list = new ArrayList<>();
        try (Connection conn = cm.getConnection();
             PreparedStatement ps = conn.prepareStatement(FIND_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            throw new RuntimeException("Error al listar huespedes", e);
        }
        return list;
    }

    @Override
    public boolean update(Guest guest) {
        try (Connection conn = cm.getConnection();
             PreparedStatement ps = conn.prepareStatement(UPDATE)) {
            ps.setString(1, guest.getDocumentId());
            ps.setString(2, guest.getFirstName());
            ps.setString(3, guest.getLastName());
            ps.setString(4, guest.getEmail());
            ps.setString(5, guest.getPhone());
            ps.setBoolean(6, guest.isActive());
            ps.setInt(7, guest.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error al actualizar huesped", e);
        }
    }

    @Override
    public boolean deleteById(Integer id) {
        try (Connection conn = cm.getConnection();
             PreparedStatement ps = conn.prepareStatement(DELETE)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error al eliminar huesped", e);
        }
    }

    @Override
    public Optional<Guest> findByDocumentId(String documentId) {
        try (Connection conn = cm.getConnection();
             PreparedStatement ps = conn.prepareStatement(FIND_BY_DOC)) {
            ps.setString(1, documentId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar huesped por documento", e);
        }
    }

    @Override
    public List<Guest> findActive() {
        List<Guest> list = new ArrayList<>();
        try (Connection conn = cm.getConnection();
             PreparedStatement ps = conn.prepareStatement(FIND_ACTIVE);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            throw new RuntimeException("Error al listar huespedes activos", e);
        }
        return list;
    }

    private Guest mapRow(ResultSet rs) throws SQLException {
        return new Guest(
                rs.getInt("id"),
                rs.getString("document_id"),
                rs.getString("first_name"),
                rs.getString("last_name"),
                rs.getString("email"),
                rs.getString("phone"),
                rs.getBoolean("active")
        );
    }
}
