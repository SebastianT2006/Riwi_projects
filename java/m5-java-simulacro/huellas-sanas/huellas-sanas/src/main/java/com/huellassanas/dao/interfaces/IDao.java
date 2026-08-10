package com.huellassanas.dao.interfaces;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Interfaz genérica DAO (Data Access Object).
 * Define el contrato CRUD que todas las implementaciones deben cumplir.
 * El tipo genérico T representa el modelo de dominio.
 *
 * Patrón DAO: separa la lógica de persistencia del resto del sistema.
 * Ningún controlador ni vista toca SQL directamente.
 */
public interface IDao<T> {

    /**
     * Inserta un nuevo registro en la base de datos.
     * @return el objeto con el ID generado asignado
     */
    T save(T entity) throws SQLException;

    /**
     * Busca un registro por su ID.
     * @return Optional vacío si no existe
     */
    Optional<T> findById(int id) throws SQLException;

    /**
     * Retorna todos los registros de la tabla.
     */
    List<T> findAll() throws SQLException;

    /**
     * Actualiza un registro existente.
     * @return true si se actualizó al menos una fila
     */
    boolean update(T entity) throws SQLException;

    /**
     * Elimina un registro por su ID.
     * @return true si se eliminó al menos una fila
     */
    boolean delete(int id) throws SQLException;
}
