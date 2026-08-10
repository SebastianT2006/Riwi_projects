package com.huellassanas.dao.interfaces;

import com.huellassanas.model.Mascota;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * Interfaz DAO específica para Mascota.
 */
public interface IMascotaDao extends IDao<Mascota> {

    /**
     * Versión transaccional: recibe una Connection ya abierta
     * para participar en la transacción del "Registro Integral".
     */
    Mascota saveWithConnection(Mascota mascota, Connection conn) throws SQLException;

    /**
     * Retorna todas las mascotas de un cliente.
     */
    List<Mascota> findByClienteId(int clienteId) throws SQLException;
}
