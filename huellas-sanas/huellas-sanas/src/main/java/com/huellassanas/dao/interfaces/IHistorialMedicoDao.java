package com.huellassanas.dao.interfaces;

import com.huellassanas.model.HistorialMedico;
import java.sql.SQLException;
import java.util.List;

/**
 * Interfaz DAO específica para HistorialMedico.
 */
public interface IHistorialMedicoDao extends IDao<HistorialMedico> {

    /**
     * Retorna el historial completo de una mascota ordenado por fecha.
     * Soluciona el problema de pérdida de historial médico de la clínica.
     */
    List<HistorialMedico> findByMascotaId(int mascotaId) throws SQLException;
}
