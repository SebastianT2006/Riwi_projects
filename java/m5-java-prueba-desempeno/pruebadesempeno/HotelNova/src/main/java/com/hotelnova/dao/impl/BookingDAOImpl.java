package com.hotelnova.dao.impl;

import com.hotelnova.dao.BookingDAO;
import com.hotelnova.db.ConnectionManager;
import com.hotelnova.model.entity.Booking;
import com.hotelnova.model.enums.BookingStatus;
import com.hotelnova.util.AppLogger;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.logging.Logger;

public class BookingDAOImpl implements BookingDAO {

    private static final Logger LOG = AppLogger.get();
    private final ConnectionManager cm = ConnectionManager.getInstance();

    private static final String INSERT =
            "INSERT INTO bookings (room_id, guest_id, user_id, check_in, check_out, status, total_cost) " +
            "VALUES (?,?,?,?,?,?,?)";
    private static final String UPDATE =
            "UPDATE bookings SET room_id=?, guest_id=?, user_id=?, check_in=?, check_out=?, status=?, total_cost=? WHERE id=?";
    private static final String DELETE        = "DELETE FROM bookings WHERE id=?";
    private static final String FIND_BY_ID    = "SELECT * FROM bookings WHERE id=?";
    private static final String FIND_ALL      = "SELECT * FROM bookings";
    private static final String FIND_ACTIVE   = "SELECT * FROM bookings WHERE status='ACTIVE'";
    private static final String FIND_BY_GUEST = "SELECT * FROM bookings WHERE guest_id=?";
    private static final String FIND_BY_ROOM  = "SELECT * FROM bookings WHERE room_id=?";
    private static final String OVERLAP_CHECK =
            "SELECT COUNT(*) FROM bookings " +
            "WHERE room_id=? AND status='ACTIVE' AND id != ? " +
            "AND check_in < ? AND check_out > ?";

    // ── Save with transaction ─────────────────────────────────────
    @Override
    public Booking save(Booking booking) {
        Connection conn = null;
        try {
            conn = cm.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement ps = conn.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS)) {
                setParams(ps, booking);
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) booking.setId(keys.getInt(1));
                }
            }

            // Update room status to OCCUPIED
            try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE rooms SET status='OCCUPIED' WHERE id=?")) {
                ps.setInt(1, booking.getRoomId());
                ps.executeUpdate();
            }

            conn.commit();
            LOG.info("Booking created: id=" + booking.getId());
            return booking;

        } catch (SQLException e) {
            rollback(conn);
            LOG.severe("Error creating booking: " + e.getMessage());
            throw new RuntimeException("Error al crear reserva", e);
        } finally {
            closeConnection(conn);
        }
    }

    // ── Checkout with transaction ─────────────────────────────────
    public boolean checkOut(int bookingId) {
        Connection conn = null;
        try {
            conn = cm.getConnection();
            conn.setAutoCommit(false);

            // Get booking to find room
            int roomId = -1;
            try (PreparedStatement ps = conn.prepareStatement(FIND_BY_ID)) {
                ps.setInt(1, bookingId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) roomId = rs.getInt("room_id");
                }
            }

            // Update booking status
            try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE bookings SET status='CHECKED_OUT' WHERE id=? AND status='ACTIVE'")) {
                ps.setInt(1, bookingId);
                int rows = ps.executeUpdate();
                if (rows == 0) {
                    conn.rollback();
                    return false;
                }
            }

            // Update room status to AVAILABLE
            if (roomId != -1) {
                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE rooms SET status='AVAILABLE' WHERE id=?")) {
                    ps.setInt(1, roomId);
                    ps.executeUpdate();
                }
            }

            conn.commit();
            LOG.info("Check-out completed for booking: " + bookingId);
            return true;

        } catch (SQLException e) {
            rollback(conn);
            LOG.severe("Error during check-out: " + e.getMessage());
            throw new RuntimeException("Error durante check-out", e);
        } finally {
            closeConnection(conn);
        }
    }

    @Override
    public Optional<Booking> findById(Integer id) {
        try (Connection conn = cm.getConnection();
             PreparedStatement ps = conn.prepareStatement(FIND_BY_ID)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar reserva", e);
        }
    }

    @Override
    public List<Booking> findAll() {
        return query(FIND_ALL, ps -> {});
    }

    @Override
    public List<Booking> findActive() {
        return query(FIND_ACTIVE, ps -> {});
    }

    @Override
    public List<Booking> findByGuestId(int guestId) {
        return query(FIND_BY_GUEST, ps -> ps.setInt(1, guestId));
    }

    @Override
    public List<Booking> findByRoomId(int roomId) {
        return query(FIND_BY_ROOM, ps -> ps.setInt(1, roomId));
    }

    @Override
    public boolean update(Booking booking) {
        try (Connection conn = cm.getConnection();
             PreparedStatement ps = conn.prepareStatement(UPDATE)) {
            setParams(ps, booking);
            ps.setInt(8, booking.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error al actualizar reserva", e);
        }
    }

    @Override
    public boolean deleteById(Integer id) {
        try (Connection conn = cm.getConnection();
             PreparedStatement ps = conn.prepareStatement(DELETE)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error al eliminar reserva", e);
        }
    }

    @Override
    public boolean hasOverlap(int roomId, LocalDate checkIn, LocalDate checkOut, int excludeBookingId) {
        try (Connection conn = cm.getConnection();
             PreparedStatement ps = conn.prepareStatement(OVERLAP_CHECK)) {
            ps.setInt(1, roomId);
            ps.setInt(2, excludeBookingId);
            ps.setDate(3, Date.valueOf(checkOut));
            ps.setDate(4, Date.valueOf(checkIn));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al verificar solapamiento", e);
        }
    }

    // ── Helpers ───────────────────────────────────────────────────
    private void setParams(PreparedStatement ps, Booking b) throws SQLException {
        ps.setInt(1, b.getRoomId());
        ps.setInt(2, b.getGuestId());
        ps.setInt(3, b.getUserId());
        ps.setDate(4, Date.valueOf(b.getCheckIn()));
        ps.setDate(5, Date.valueOf(b.getCheckOut()));
        ps.setString(6, b.getStatus().name());
        ps.setDouble(7, b.getTotalCost());
    }

    private Booking mapRow(ResultSet rs) throws SQLException {
        return new Booking(
                rs.getInt("id"),
                rs.getInt("room_id"),
                rs.getInt("guest_id"),
                rs.getInt("user_id"),
                rs.getDate("check_in").toLocalDate(),
                rs.getDate("check_out").toLocalDate(),
                BookingStatus.valueOf(rs.getString("status")),
                rs.getDouble("total_cost")
        );
    }

    @FunctionalInterface
    interface ParamSetter { void set(PreparedStatement ps) throws SQLException; }

    private List<Booking> query(String sql, ParamSetter setter) {
        List<Booking> list = new ArrayList<>();
        try (Connection conn = cm.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            setter.set(ps);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error en consulta de reservas", e);
        }
        return list;
    }

    private void rollback(Connection conn) {
        if (conn != null) try { conn.rollback(); } catch (SQLException ignored) {}
    }

    private void closeConnection(Connection conn) {
        if (conn != null) try {
            conn.setAutoCommit(true);
            conn.close();
        } catch (SQLException ignored) {}
    }
}
