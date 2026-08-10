package com.huellassanas.controller;

import com.huellassanas.model.Mascota;
import com.huellassanas.service.MascotaService;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Controlador de Mascotas.
 * Expone el flujo de Registro Integral (mascota + cita en una tx).
 */
public class MascotaController {

    private final MascotaService mascotaService;

    public MascotaController(MascotaService mascotaService) {
        this.mascotaService = mascotaService;
    }

    /**
     * Flujo Registro Integral: crea mascota + primera cita en una sola transacción.
     * Lanza IllegalStateException si hay conflicto de horario.
     */
    public Mascota registroIntegral(Mascota mascota, int veterinarioId,
                                    LocalDateTime fechaHora, String motivo) {
        return mascotaService.registroIntegral(mascota, veterinarioId, fechaHora, motivo);
    }

    public Mascota guardar(Mascota m)          { return mascotaService.guardar(m); }
    public List<Mascota> listarTodas()         { return mascotaService.listarTodas(); }
    public List<Mascota> listarPorCliente(int clienteId) { return mascotaService.listarPorCliente(clienteId); }
    public Optional<Mascota> buscarPorId(int id)         { return mascotaService.buscarPorId(id); }
    public boolean actualizar(Mascota m)       { return mascotaService.actualizar(m); }
    public boolean eliminar(int id)            { return mascotaService.eliminar(id); }
}
