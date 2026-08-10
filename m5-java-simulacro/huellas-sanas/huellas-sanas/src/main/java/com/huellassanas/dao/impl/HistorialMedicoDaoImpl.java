package com.huellassanas.dao.impl;

import com.huellassanas.config.DatabaseConnection;
import com.huellassanas.dao.interfaces.IHistorialMedicoDao;
import com.huellassanas.model.HistorialMedico;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implementación JDBC del DAO de HistorialMedico.
 * Soluciona el problema crítico de "Pérdida del historial médico".
 */
public class HistorialMedicoDaoImpl implements IHistorialMedicoDao {

    private final Connection conn;

    public HistorialMedicoDaoImpl() {
        this.conn = DatabaseConnection.getInstance().getConnection();
    }

    private HistorialMedico mapRow(ResultSet rs) throws SQLException {
        HistorialMedico h = new HistorialMedico();
        h.setId(rs.getInt("id"));
        h.setCitaId(rs.getInt("cita_id"));
        h.setMascotaId(rs.getInt("mascota_id"));
        h.setDiagnostico(rs.getString("diagnostico"));
        h.setTratamiento(rs.getString("tratamiento"));
        h.setVacunaAplicada(rs.getString("vacuna_aplicada"));
        Timestamp ts = rs.getTimestamp("fecha_registro");
        if (ts != null) h.setFechaRegistro(ts.toLocalDateTime());
        try { h.setNombreMascota(rs.getString("nombre_mascota")); } catch (SQLException ignored) {}
        return h;
    }

    @Override
    public HistorialMedico save(HistorialMedico h) throws SQLException {
        String sql = "INSERT INTO historial_medico (cita_id, mascota_id, diagnostico, tratamiento, vacuna_aplicada) VALUES (?,?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, h.getCitaId());
            ps.setInt(2, h.getMascotaId());
            ps.setString(3, h.getDiagnostico());
            ps.setString(4, h.getTratamiento());
            ps.setString(5, h.getVacunaAplicada());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) h.setId(keys.getInt(1));
            }
        }
        return h;
    }

    @Override
    public List<HistorialMedico> findByMascotaId(int mascotaId) throws SQLException {
        List<HistorialMedico> lista = new ArrayList<>();
        String sql = """
            SELECT h.*, m.nombre AS nombre_mascota
            FROM historial_medico h
            JOIN mascotas m ON h.mascota_id = m.id
            WHERE h.mascota_id = ?
            ORDER BY h.fecha_registro DESC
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
    public Optional<HistorialMedico> findById(int id) throws SQLException {
        String sql = "SELECT h.*, m.nombre AS nombre_mascota FROM historial_medico h JOIN mascotas m ON h.mascota_id = m.id WHERE h.id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
            }
        }
        return Optional.empty();
    }

    @Override
    public List<HistorialMedico> findAll() throws SQLException {
        List<HistorialMedico> lista = new ArrayList<>();
        String sql = "SELECT h.*, m.nombre AS nombre_mascota FROM historial_medico h JOIN mascotas m ON h.mascota_id = m.id ORDER BY h.fecha_registro DESC";
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(mapRow(rs));
        }
        return lista;
    }

    @Override
    public boolean update(HistorialMedico h) throws SQLException {
        String sql = "UPDATE historial_medico SET diagnostico=?, tratamiento=?, vacuna_aplicada=? WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, h.getDiagnostico());
            ps.setString(2, h.getTratamiento());
            ps.setString(3, h.getVacunaAplicada());
            ps.setInt(4, h.getId());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM historial_medico WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }
}
