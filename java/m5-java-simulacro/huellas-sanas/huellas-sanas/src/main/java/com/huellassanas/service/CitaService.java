package com.huellassanas.service;

import com.huellassanas.dao.interfaces.ICitaDao;
import com.huellassanas.model.Cita;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Servicio de Citas.
 * Contiene la regla de negocio más crítica del sistema:
 * la validación de conflictos de horario para veterinarios.
 *
 * Esta lógica vive aquí (no en el DAO ni en la vista) para
 * garantizar el desacoplamiento total del patrón MVC.
 */
public class CitaService {

    private final ICitaDao citaDao;

    public CitaService(ICitaDao citaDao) {
        this.citaDao = citaDao;
    }

    /**
     * Agenda una nueva cita validando que no haya conflicto de horario.
     *
     * @throws IllegalStateException si ya existe una cita para ese veterinario en ese horario
     */
    public Cita agendarCita(int mascotaId, int veterinarioId,
                            LocalDateTime fechaHora, String motivo) {
        try {
            // ===== VALIDACIÓN CRÍTICA DE NEGOCIO =====
            if (citaDao.existeConflictoHorario(veterinarioId, fechaHora)) {
                throw new IllegalStateException(
                    "Conflicto de horario: el veterinario ya tiene una cita agendada el "
                    + fechaHora + ". Por favor elige otro horario."
                );
            }

            if (fechaHora.isBefore(LocalDateTime.now())) {
                throw new IllegalArgumentException("No se puede agendar una cita en el pasado.");
            }

            Cita nueva = new Cita(0, mascotaId, veterinarioId, fechaHora, motivo, Cita.Estado.PENDIENTE);
            return citaDao.save(nueva);

        } catch (SQLException e) {
            throw new RuntimeException("Error al agendar cita: " + e.getMessage(), e);
        }
    }

    /**
     * Cancela una cita existente cambiando su estado a CANCELADA.
     */
    public void cancelarCita(int citaId) {
        try {
            Optional<Cita> opt = citaDao.findById(citaId);
            Cita cita = opt.orElseThrow(() -> new IllegalArgumentException("Cita no encontrada: " + citaId));

            if (cita.getEstado() == Cita.Estado.COMPLETADA) {
                throw new IllegalStateException("No se puede cancelar una cita ya completada.");
            }

            cita.setEstado(Cita.Estado.CANCELADA);
            citaDao.update(cita);

        } catch (SQLException e) {
            throw new RuntimeException("Error al cancelar cita: " + e.getMessage(), e);
        }
    }

    public List<Cita> listarTodas() {
        try { return citaDao.findAll(); }
        catch (SQLException e) { throw new RuntimeException(e); }
    }

    public List<Cita> listarPorMascota(int mascotaId) {
        try { return citaDao.findByMascotaId(mascotaId); }
        catch (SQLException e) { throw new RuntimeException(e); }
    }

    public Optional<Cita> buscarPorId(int id) {
        try { return citaDao.findById(id); }
        catch (SQLException e) { throw new RuntimeException(e); }
    }
}
