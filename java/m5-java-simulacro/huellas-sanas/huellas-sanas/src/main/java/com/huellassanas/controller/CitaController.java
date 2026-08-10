package com.huellassanas.controller;

import com.huellassanas.model.Cita;
import com.huellassanas.service.CitaService;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Controlador de Citas.
 * Agnóstico de vista: consola y Swing usan exactamente el mismo controlador.
 */
public class CitaController {

    private final CitaService citaService;

    public CitaController(CitaService citaService) {
        this.citaService = citaService;
    }

    /**
     * Agenda una cita. Lanza IllegalStateException si hay conflicto de horario.
     */
    public Cita agendar(int mascotaId, int veterinarioId,
                        LocalDateTime fechaHora, String motivo) {
        return citaService.agendarCita(mascotaId, veterinarioId, fechaHora, motivo);
    }

    public void cancelar(int citaId) {
        citaService.cancelarCita(citaId);
    }

    public List<Cita> listarTodas() {
        return citaService.listarTodas();
    }

    public List<Cita> listarPorMascota(int mascotaId) {
        return citaService.listarPorMascota(mascotaId);
    }

    public Optional<Cita> buscarPorId(int id) {
        return citaService.buscarPorId(id);
    }
}
