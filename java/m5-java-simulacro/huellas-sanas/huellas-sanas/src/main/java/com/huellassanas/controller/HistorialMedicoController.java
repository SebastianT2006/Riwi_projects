package com.huellassanas.controller;

import com.huellassanas.model.HistorialMedico;
import com.huellassanas.service.HistorialMedicoService;

import java.util.List;

/**
 * Controlador de Historial Médico.
 */
public class HistorialMedicoController {

    private final HistorialMedicoService historialService;

    public HistorialMedicoController(HistorialMedicoService historialService) {
        this.historialService = historialService;
    }

    public HistorialMedico registrar(int citaId, int mascotaId,
                                     String diagnostico, String tratamiento, String vacuna) {
        return historialService.registrar(citaId, mascotaId, diagnostico, tratamiento, vacuna);
    }

    public List<HistorialMedico> historialDeMascota(int mascotaId) {
        return historialService.historialDeMascota(mascotaId);
    }

    public List<HistorialMedico> listarTodos() {
        return historialService.listarTodos();
    }
}
