package com.huellassanas.dao.interfaces;

import com.huellassanas.model.Cliente;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Interfaz DAO específica para Cliente.
 */
public interface IClienteDao extends IDao<Cliente> {

    /**
     * Busca clientes cuyo nombre o apellido contenga el texto dado.
     */
    List<Cliente> findByNombre(String nombre) throws SQLException;

    /**
     * Busca un cliente por su email.
     */
    Optional<Cliente> findByEmail(String email) throws SQLException;
}
