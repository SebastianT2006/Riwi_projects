package com.huellassanas.dao.impl;

import com.huellassanas.config.DatabaseConnection;
import com.huellassanas.dao.interfaces.IVeterinarioDao;
import com.huellassanas.model.Veterinario;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implementación JDBC del DAO de Veterinario.
 * La tabla veterinarios tiene FK a usuarios, por lo que el JOIN
 * trae email y nombre del usuario asociado.
 */
public class VeterinarioDaoImpl implements IVeterinarioDao {

    private final Connection conn;

    public VeterinarioDaoImpl() {
        this.conn = DatabaseConnection.getInstance().getConnection();
    }

    private Veterinario mapRow(ResultSet rs) throws SQLException {
        return new Veterinario(
            rs.getInt("id"),
            rs.getInt("usuario_id"),
            rs.getString("nombre"),
            rs.getString("email"),
            rs.getString("especialidad"),
            rs.getString("licencia")
        );
    }

    @Override
    public Veterinario save(Veterinario v) throws SQLException {
        String sql = "INSERT INTO veterinarios (usuario_id, especialidad, licencia) VALUES (?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, v.getUsuarioId());
            ps.setString(2, v.getEspecialidad());
            ps.setString(3, v.getLicencia());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) v.setId(keys.getInt(1));
            }
        }
        return v;
    }

    @Override
    public Optional<Veterinario> findById(int id) throws SQLException {
        String sql = """
            SELECT v.id, v.usuario_id, v.especialidad, v.licencia,
                   u.nombre, u.email
            FROM veterinarios v
            JOIN usuarios u ON v.usuario_id = u.id
            WHERE v.id = ?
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
    public List<Veterinario> findAll() throws SQLException {
        List<Veterinario> lista = new ArrayList<>();
        String sql = """
            SELECT v.id, v.usuario_id, v.especialidad, v.licencia,
                   u.nombre, u.email
            FROM veterinarios v
            JOIN usuarios u ON v.usuario_id = u.id
            ORDER BY u.nombre
            """;
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(mapRow(rs));
        }
        return lista;
    }

    @Override
    public boolean update(Veterinario v) throws SQLException {
        String sql = "UPDATE veterinarios SET especialidad=?, licencia=? WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, v.getEspecialidad());
            ps.setString(2, v.getLicencia());
            ps.setInt(3, v.getId());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM veterinarios WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }
}
