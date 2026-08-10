package com.huellassanas.dao.interfaces;

import com.huellassanas.model.Usuario;
import java.sql.SQLException;
import java.util.Optional;

/**
 * Interfaz DAO específica para Usuario.
 * Extiende IDao<Usuario> y agrega métodos propios del dominio de autenticación.
 */
public interface IUsuarioDao extends IDao<Usuario> {

    /**
     * Busca un usuario por su email (usado en el proceso de login).
     */
    Optional<Usuario> findByEmail(String email) throws SQLException;
}
