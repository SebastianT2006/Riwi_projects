package com.huellassanas.dao.interfaces;

import com.huellassanas.model.Cita;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Interfaz DAO específica para Cita.
 * Agrega métodos para manejo transaccional y validación de conflictos.
 */
public interface ICitaDao extends IDao<Cita> {

    /**
     * Verifica si un veterinario ya tiene una cita a la fecha y hora indicadas.
     * Regla de negocio crítica: previene conflictos de agenda.
     *
     * @return true si existe conflicto (la cita NO puede agendarse)
     */
    boolean existeConflictoHorario(int veterinarioId, LocalDateTime fechaHora) throws SQLException;

    /**
     * Versión transaccional de save: permite pasar una Connection externa
     * para coordinar el commit/rollback desde el Service.
     * Usada en el flujo "Registro Integral" (mascota + cita en una sola tx).
     */
    Cita saveWithConnection(Cita cita, Connection conn) throws SQLException;

    /**
     * Retorna todas las citas de una mascota específica.
     */
    List<Cita> findByMascotaId(int mascotaId) throws SQLException;

    /**
     * Retorna las citas de un veterinario en un rango de fechas.
     */
    List<Cita> findByVeterinario(int veterinarioId) throws SQLException;
}
