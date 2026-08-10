package com.huellassanas.dao.impl;

import com.huellassanas.config.DatabaseConnection;
import com.huellassanas.dao.interfaces.IMascotaDao;
import com.huellassanas.model.Mascota;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implementación JDBC del DAO de Mascota.
 * Incluye saveWithConnection() para participar en la
 * Transacción del flujo "Registro Integral" coordinada desde MascotaService.
 */
public class MascotaDaoImpl implements IMascotaDao {

    private final Connection conn;

    public MascotaDaoImpl() {
        this.conn = DatabaseConnection.getInstance().getConnection();
    }

    private Mascota mapRow(ResultSet rs) throws SQLException {
        Mascota m = new Mascota();
        m.setId(rs.getInt("id"));
        m.setClienteId(rs.getInt("cliente_id"));
        m.setNombre(rs.getString("nombre"));
        m.setEspecie(rs.getString("especie"));
        m.setRaza(rs.getString("raza"));
        Date fecha = rs.getDate("fecha_nac");
        if (fecha != null) m.setFechaNacimiento(fecha.toLocalDate());
        String sexo = rs.getString("sexo");
        if (sexo != null && !sexo.isEmpty()) m.setSexo(sexo.charAt(0));
        // nombre del cliente (viene del JOIN en consultas con alias)
        try { m.setNombreCliente(rs.getString("nombre_cliente")); } catch (SQLException ignored) {}
        return m;
    }

    private void bindMascota(PreparedStatement ps, Mascota m) throws SQLException {
        ps.setInt(1, m.getClienteId());
        ps.setString(2, m.getNombre());
        ps.setString(3, m.getEspecie());
        ps.setString(4, m.getRaza());
        ps.setDate(5, m.getFechaNacimiento() != null ? Date.valueOf(m.getFechaNacimiento()) : null);
        ps.setString(6, String.valueOf(m.getSexo()));
    }

    @Override
    public Mascota save(Mascota m) throws SQLException {
        return saveWithConnection(m, this.conn);
    }

    /**
     * Versión transaccional: recibe la Connection con autoCommit=false
     * gestionada por MascotaService en el flujo "Registro Integral".
     */
    @Override
    public Mascota saveWithConnection(Mascota m, Connection conn) throws SQLException {
        String sql = "INSERT INTO mascotas (cliente_id, nombre, especie, raza, fecha_nac, sexo) VALUES (?,?,?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bindMascota(ps, m);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) m.setId(keys.getInt(1));
            }
        }
        return m;
    }

    @Override
    public Optional<Mascota> findById(int id) throws SQLException {
        String sql = """
            SELECT m.*, CONCAT(c.nombre, ' ', c.apellido) AS nombre_cliente
            FROM mascotas m
            JOIN clientes c ON m.cliente_id = c.id
            WHERE m.id = ?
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
    public List<Mascota> findAll() throws SQLException {
        List<Mascota> lista = new ArrayList<>();
        String sql = """
            SELECT m.*, CONCAT(c.nombre, ' ', c.apellido) AS nombre_cliente
            FROM mascotas m
            JOIN clientes c ON m.cliente_id = c.id
            ORDER BY m.nombre
            """;
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(mapRow(rs));
        }
        return lista;
    }

    @Override
    public List<Mascota> findByClienteId(int clienteId) throws SQLException {
        List<Mascota> lista = new ArrayList<>();
        String sql = """
            SELECT m.*, CONCAT(c.nombre, ' ', c.apellido) AS nombre_cliente
            FROM mascotas m
            JOIN clientes c ON m.cliente_id = c.id
            WHERE m.cliente_id = ?
            ORDER BY m.nombre
            """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, clienteId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapRow(rs));
            }
        }
        return lista;
    }

    @Override
    public boolean update(Mascota m) throws SQLException {
        String sql = "UPDATE mascotas SET cliente_id=?, nombre=?, especie=?, raza=?, fecha_nac=?, sexo=? WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            bindMascota(ps, m);
            ps.setInt(7, m.getId());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM mascotas WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }
}
