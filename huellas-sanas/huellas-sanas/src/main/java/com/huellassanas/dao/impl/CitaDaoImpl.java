package com.huellassanas.dao.impl;

import com.huellassanas.config.DatabaseConnection;
import com.huellassanas.dao.interfaces.ICitaDao;
import com.huellassanas.model.Cita;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implementación JDBC del DAO de Cita.
 * Incluye la validación de conflictos de horario (regla de negocio crítica)
 * y saveWithConnection() para el flujo transaccional "Registro Integral".
 */
public class CitaDaoImpl implements ICitaDao {

    private final Connection conn;

    public CitaDaoImpl() {
        this.conn = DatabaseConnection.getInstance().getConnection();
    }

    private Cita mapRow(ResultSet rs) throws SQLException {
        Cita c = new Cita();
        c.setId(rs.getInt("id"));
        c.setMascotaId(rs.getInt("mascota_id"));
        c.setVeterinarioId(rs.getInt("veterinario_id"));
        Timestamp ts = rs.getTimestamp("fecha_hora");
        if (ts != null) c.setFechaHora(ts.toLocalDateTime());
        c.setMotivo(rs.getString("motivo"));
        c.setEstado(Cita.Estado.valueOf(rs.getString("estado")));
        // Datos del JOIN (opcionales, si vienen en la query)
        try { c.setNombreMascota(rs.getString("nombre_mascota")); } catch (SQLException ignored) {}
        try { c.setNombreVeterinario(rs.getString("nombre_vet")); } catch (SQLException ignored) {}
        return c;
    }

    /**
     * Verifica si el veterinario ya tiene una cita exacta en esa fecha y hora.
     * Esta consulta es la que resuelve el problema de "Conflictos de Agenda".
     */
    @Override
    public boolean existeConflictoHorario(int veterinarioId, LocalDateTime fechaHora) throws SQLException {
        String sql = "SELECT COUNT(*) FROM citas WHERE veterinario_id = ? AND fecha_hora = ? AND estado != 'CANCELADA'";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, veterinarioId);
            ps.setTimestamp(2, Timestamp.valueOf(fechaHora));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    @Override
    public Cita save(Cita cita) throws SQLException {
        return saveWithConnection(cita, this.conn);
    }

    /**
     * Versión transaccional: recibe la Connection con autoCommit=false
     * gestionada desde MascotaService en el "Registro Integral".
     */
    @Override
    public Cita saveWithConnection(Cita cita, Connection conn) throws SQLException {
        String sql = "INSERT INTO citas (mascota_id, veterinario_id, fecha_hora, motivo, estado) VALUES (?,?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, cita.getMascotaId());
            ps.setInt(2, cita.getVeterinarioId());
            ps.setTimestamp(3, Timestamp.valueOf(cita.getFechaHora()));
            ps.setString(4, cita.getMotivo());
            ps.setString(5, cita.getEstado().name());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) cita.setId(keys.getInt(1));
            }
        }
        return cita;
    }

    @Override
    public Optional<Cita> findById(int id) throws SQLException {
        String sql = """
            SELECT c.*,
                   m.nombre AS nombre_mascota,
                   u.nombre AS nombre_vet
            FROM citas c
            JOIN mascotas m      ON c.mascota_id     = m.id
            JOIN veterinarios v  ON c.veterinario_id = v.id
            JOIN usuarios u      ON v.usuario_id     = u.id
            WHERE c.id = ?
            """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
            }
        }
        return Optional.empty();
    }

    @Override
    public List<Cita> findAll() throws SQLException {
        List<Cita> lista = new ArrayList<>();
        String sql = """
            SELECT c.*,
                   m.nombre AS nombre_mascota,
                   u.nombre AS nombre_vet
            FROM citas c
            JOIN mascotas m      ON c.mascota_id     = m.id
            JOIN veterinarios v  ON c.veterinario_id = v.id
            JOIN usuarios u      ON v.usuario_id     = u.id
            ORDER BY c.fecha_hora DESC
            """;
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(mapRow(rs));
        }
        return lista;
    }

    @Override
    public List<Cita> findByMascotaId(int mascotaId) throws SQLException {
        List<Cita> lista = new ArrayList<>();
        String sql = """
            SELECT c.*,
                   m.nombre AS nombre_mascota,
                   u.nombre AS nombre_vet
            FROM citas c
            JOIN mascotas m      ON c.mascota_id     = m.id
            JOIN veterinarios v  ON c.veterinario_id = v.id
            JOIN usuarios u      ON v.usuario_id     = u.id
            WHERE c.mascota_id = ?
            ORDER BY c.fecha_hora DESC
            """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, mascotaId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapRow(rs));
            }
        }
        return lista;
    }

    @Override
    public List<Cita> findByVeterinario(int veterinarioId) throws SQLException {
        List<Cita> lista = new ArrayList<>();
        String sql = """
            SELECT c.*,
                   m.nombre AS nombre_mascota,
                   u.nombre AS nombre_vet
            FROM citas c
            JOIN mascotas m      ON c.mascota_id     = m.id
            JOIN veterinarios v  ON c.veterinario_id = v.id
            JOIN usuarios u      ON v.usuario_id     = u.id
            WHERE c.veterinario_id = ?
            ORDER BY c.fecha_hora
            """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, veterinarioId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapRow(rs));
            }
        }
        return lista;
    }

    @Override
    public boolean update(Cita c) throws SQLException {
        String sql = "UPDATE citas SET mascota_id=?, veterinario_id=?, fecha_hora=?, motivo=?, estado=? WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, c.getMascotaId());
            ps.setInt(2, c.getVeterinarioId());
            ps.setTimestamp(3, Timestamp.valueOf(c.getFechaHora()));
            ps.setString(4, c.getMotivo());
            ps.setString(5, c.getEstado().name());
            ps.setInt(6, c.getId());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM citas WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }
}
