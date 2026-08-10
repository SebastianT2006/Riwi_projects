package com.huellassanas.model;

import java.time.LocalDateTime;

/**
 * Modelo Cita: representa una consulta médica agendada.
 * Su restricción crítica de negocio (no solapamiento de horarios)
 * se valida en CitaService antes de persistir.
 */
public class Cita {

    public enum Estado { PENDIENTE, COMPLETADA, CANCELADA }

    private int           id;
    private int           mascotaId;
    private int           veterinarioId;
    private LocalDateTime fechaHora;
    private String        motivo;
    private Estado        estado;

    // Datos denormalizados para vistas (no se persisten)
    private String nombreMascota;
    private String nombreVeterinario;

    public Cita() {}

    public Cita(int id, int mascotaId, int veterinarioId,
                LocalDateTime fechaHora, String motivo, Estado estado) {
        this.id            = id;
        this.mascotaId     = mascotaId;
        this.veterinarioId = veterinarioId;
        this.fechaHora     = fechaHora;
        this.motivo        = motivo;
        this.estado        = estado;
    }

    // ===== Getters y Setters =====
    public int getId()                           { return id; }
    public void setId(int id)                    { this.id = id; }

    public int getMascotaId()                    { return mascotaId; }
    public void setMascotaId(int mascotaId)      { this.mascotaId = mascotaId; }

    public int getVeterinarioId()                      { return veterinarioId; }
    public void setVeterinarioId(int veterinarioId)    { this.veterinarioId = veterinarioId; }

    public LocalDateTime getFechaHora()                { return fechaHora; }
    public void setFechaHora(LocalDateTime fechaHora)  { this.fechaHora = fechaHora; }

    public String getMotivo()                    { return motivo; }
    public void setMotivo(String motivo)         { this.motivo = motivo; }

    public Estado getEstado()                    { return estado; }
    public void setEstado(Estado estado)         { this.estado = estado; }

    public String getNombreMascota()                     { return nombreMascota; }
    public void setNombreMascota(String nombreMascota)   { this.nombreMascota = nombreMascota; }

    public String getNombreVeterinario()                         { return nombreVeterinario; }
    public void setNombreVeterinario(String nombreVeterinario)   { this.nombreVeterinario = nombreVeterinario; }

    @Override
    public String toString() {
        return "[" + estado + "] " + fechaHora + " | " + nombreMascota
               + " con Dr. " + nombreVeterinario + " | " + motivo;
    }
}
