package com.huellassanas.service;

import com.huellassanas.dao.interfaces.IVeterinarioDao;
import com.huellassanas.model.Veterinario;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Servicio de Veterinarios.
 * Centraliza la lógica de negocio relacionada con los profesionales médicos.
 */
public class VeterinarioService {

    private final IVeterinarioDao veterinarioDao;

    public VeterinarioService(IVeterinarioDao veterinarioDao) {
        this.veterinarioDao = veterinarioDao;
    }

    public Veterinario guardar(Veterinario v) {
        try { return veterinarioDao.save(v); }
        catch (SQLException e) { throw new RuntimeException("Error al guardar veterinario: " + e.getMessage(), e); }
    }

    public List<Veterinario> listarTodos() {
        try { return veterinarioDao.findAll(); }
        catch (SQLException e) { throw new RuntimeException(e); }
    }

    public Optional<Veterinario> buscarPorId(int id) {
        try { return veterinarioDao.findById(id); }
        catch (SQLException e) { throw new RuntimeException(e); }
    }

    public boolean actualizar(Veterinario v) {
        try { return veterinarioDao.update(v); }
        catch (SQLException e) { throw new RuntimeException(e); }
    }

    public boolean eliminar(int id) {
        try { return veterinarioDao.delete(id); }
        catch (SQLException e) { throw new RuntimeException(e); }
    }
}
