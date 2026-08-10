package com.huellassanas.service;

import com.huellassanas.config.DatabaseConnection;
import com.huellassanas.dao.interfaces.ICitaDao;
import com.huellassanas.dao.interfaces.IMascotaDao;
import com.huellassanas.model.Cita;
import com.huellassanas.model.Mascota;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Servicio de Mascotas.
 *
 * Implementa el "Registro Integral": ingreso de una nueva mascota
 * y agendamiento de su primera cita en una sola Transacción JDBC.
 *
 * Si el agendamiento falla, se hace ROLLBACK y la mascota NO queda
 * persistida (no se generan datos huérfanos).
 */
public class MascotaService {

    private final IMascotaDao mascotaDao;
    private final ICitaDao    citaDao;

    public MascotaService(IMascotaDao mascotaDao, ICitaDao citaDao) {
        this.mascotaDao = mascotaDao;
        this.citaDao    = citaDao;
    }

    /**
     * ===== FLUJO CRÍTICO: REGISTRO INTEGRAL =====
     * Inserta la mascota y su primera cita en una sola transacción.
     *
     * Garantías:
     * - Si la cita falla (conflicto de horario, error de BD), se hace ROLLBACK.
     * - Nunca quedan mascotas sin su cita inicial registrada.
     *
     * @throws IllegalStateException si hay conflicto de horario en la cita
     */
    public Mascota registroIntegral(Mascota mascota, int veterinarioId,
                                    LocalDateTime fechaHora, String motivoCita) {

        Connection conn = DatabaseConnection.getInstance().getConnection();

        try {
            // 1. Desactivar autocommit: iniciamos la transacción manualmente
            conn.setAutoCommit(false);

            // 2. Validar conflicto de horario ANTES de insertar nada
            if (citaDao.existeConflictoHorario(veterinarioId, fechaHora)) {
                throw new IllegalStateException(
                    "Conflicto de horario: ya existe una cita para ese veterinario a las " + fechaHora
                );
            }

            // 3. Insertar mascota usando la connection de la transacción
            Mascota savedMascota = mascotaDao.saveWithConnection(mascota, conn);

            // 4. Crear e insertar la cita vinculada a la mascota recién creada
            Cita cita = new Cita(0, savedMascota.getId(), veterinarioId,
                                 fechaHora, motivoCita, Cita.Estado.PENDIENTE);
            citaDao.saveWithConnection(cita, conn);

            // 5. Todo salió bien → confirmar la transacción
            conn.commit();
            System.out.println("[TX] Registro Integral completado. Mascota ID: " + savedMascota.getId());
            return savedMascota;

        } catch (IllegalStateException e) {
            // Error de negocio: revertir para no dejar datos huérfanos
            rollback(conn);
            throw e;

        } catch (SQLException e) {
            rollback(conn);
            throw new RuntimeException("Error en Registro Integral: " + e.getMessage(), e);

        } finally {
            // 6. Restaurar autocommit para operaciones futuras
            try { conn.setAutoCommit(true); } catch (SQLException ignored) {}
        }
    }

    private void rollback(Connection conn) {
        try {
            conn.rollback();
            System.out.println("[TX] ROLLBACK ejecutado. No se guardaron datos.");
        } catch (SQLException ex) {
            System.err.println("[TX] Error en ROLLBACK: " + ex.getMessage());
        }
    }

    // ===== Operaciones simples =====

    public Mascota guardar(Mascota m) {
        try { return mascotaDao.save(m); }
        catch (SQLException e) { throw new RuntimeException(e); }
    }

    public List<Mascota> listarTodas() {
        try { return mascotaDao.findAll(); }
        catch (SQLException e) { throw new RuntimeException(e); }
    }

    public List<Mascota> listarPorCliente(int clienteId) {
        try { return mascotaDao.findByClienteId(clienteId); }
        catch (SQLException e) { throw new RuntimeException(e); }
    }

    public Optional<Mascota> buscarPorId(int id) {
        try { return mascotaDao.findById(id); }
        catch (SQLException e) { throw new RuntimeException(e); }
    }

    public boolean actualizar(Mascota m) {
        try { return mascotaDao.update(m); }
        catch (SQLException e) { throw new RuntimeException(e); }
    }

    public boolean eliminar(int id) {
        try { return mascotaDao.delete(id); }
        catch (SQLException e) { throw new RuntimeException(e); }
    }
}
