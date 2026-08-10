package com.huellassanas.model;

import java.time.LocalDateTime;

/**
 * Modelo HistorialMedico: registra diagnósticos y tratamientos
 * de una mascota vinculados a una cita específica.
 * Soluciona el problema de pérdida de historial médico.
 */
public class HistorialMedico {

    private int           id;
    private int           citaId;
    private int           mascotaId;
    private String        diagnostico;
    private String        tratamiento;
    private String        vacunaAplicada;
    private LocalDateTime fechaRegistro;

    // Dato denormalizado para vistas
    private String nombreMascota;

    public HistorialMedico() {}

    public HistorialMedico(int citaId, int mascotaId, String diagnostico,
                           String tratamiento, String vacunaAplicada) {
        this.citaId         = citaId;
        this.mascotaId      = mascotaId;
        this.diagnostico    = diagnostico;
        this.tratamiento    = tratamiento;
        this.vacunaAplicada = vacunaAplicada;
    }

    // ===== Getters y Setters =====
    public int getId()                               { return id; }
    public void setId(int id)                        { this.id = id; }

    public int getCitaId()                           { return citaId; }
    public void setCitaId(int citaId)                { this.citaId = citaId; }

    public int getMascotaId()                        { return mascotaId; }
    public void setMascotaId(int mascotaId)          { this.mascotaId = mascotaId; }

    public String getDiagnostico()                       { return diagnostico; }
    public void setDiagnostico(String diagnostico)       { this.diagnostico = diagnostico; }

    public String getTratamiento()                       { return tratamiento; }
    public void setTratamiento(String tratamiento)       { this.tratamiento = tratamiento; }

    public String getVacunaAplicada()                        { return vacunaAplicada; }
    public void setVacunaAplicada(String vacunaAplicada)     { this.vacunaAplicada = vacunaAplicada; }

    public LocalDateTime getFechaRegistro()                  { return fechaRegistro; }
    public void setFechaRegistro(LocalDateTime fechaRegistro){ this.fechaRegistro = fechaRegistro; }

    public String getNombreMascota()                         { return nombreMascota; }
    public void setNombreMascota(String nombreMascota)       { this.nombreMascota = nombreMascota; }
}
