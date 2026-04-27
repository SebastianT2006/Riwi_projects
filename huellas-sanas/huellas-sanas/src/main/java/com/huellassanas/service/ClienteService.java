package com.huellassanas.service;

import com.huellassanas.dao.interfaces.IClienteDao;
import com.huellassanas.model.Cliente;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Servicio de Clientes (dueños de mascotas).
 */
public class ClienteService {

    private final IClienteDao clienteDao;

    public ClienteService(IClienteDao clienteDao) {
        this.clienteDao = clienteDao;
    }

    public Cliente guardar(Cliente c) {
        try {
            if (clienteDao.findByEmail(c.getEmail()).isPresent()) {
                throw new IllegalArgumentException("Ya existe un cliente con ese email: " + c.getEmail());
            }
            return clienteDao.save(c);
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    public List<Cliente> listarTodos() {
        try { return clienteDao.findAll(); }
        catch (SQLException e) { throw new RuntimeException(e); }
    }

    public List<Cliente> buscarPorNombre(String nombre) {
        try { return clienteDao.findByNombre(nombre); }
        catch (SQLException e) { throw new RuntimeException(e); }
    }

    public Optional<Cliente> buscarPorId(int id) {
        try { return clienteDao.findById(id); }
        catch (SQLException e) { throw new RuntimeException(e); }
    }

    public boolean actualizar(Cliente c) {
        try { return clienteDao.update(c); }
        catch (SQLException e) { throw new RuntimeException(e); }
    }

    public boolean eliminar(int id) {
        try { return clienteDao.delete(id); }
        catch (SQLException e) { throw new RuntimeException(e); }
    }
}
