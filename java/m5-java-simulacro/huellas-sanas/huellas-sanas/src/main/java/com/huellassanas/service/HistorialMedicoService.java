package com.huellassanas.service;

import com.huellassanas.dao.interfaces.IHistorialMedicoDao;
import com.huellassanas.model.HistorialMedico;

import java.sql.SQLException;
import java.util.List;

/**
 * Servicio de Historial Médico.
 * Soluciona el problema de "Pérdida de historial médico":
 * centraliza todos los diagnósticos y tratamientos por mascota.
 */
public class HistorialMedicoService {

    private final IHistorialMedicoDao historialDao;

    public HistorialMedicoService(IHistorialMedicoDao historialDao) {
        this.historialDao = historialDao;
    }

    public HistorialMedico registrar(int citaId, int mascotaId,
                                     String diagnostico, String tratamiento, String vacuna) {
        if (diagnostico == null || diagnostico.isBlank()) {
            throw new IllegalArgumentException("El diagnóstico no puede estar vacío.");
        }
        HistorialMedico h = new HistorialMedico(citaId, mascotaId, diagnostico, tratamiento, vacuna);
        try { return historialDao.save(h); }
        catch (SQLException e) { throw new RuntimeException(e); }
    }

    public List<HistorialMedico> historialDeMascota(int mascotaId) {
        try { return historialDao.findByMascotaId(mascotaId); }
        catch (SQLException e) { throw new RuntimeException(e); }
    }

    public List<HistorialMedico> listarTodos() {
        try { return historialDao.findAll(); }
        catch (SQLException e) { throw new RuntimeException(e); }
    }
}
