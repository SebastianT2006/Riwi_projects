package com.huellassanas.model;

/**
 * Modelo Veterinario: profesional médico del sistema.
 * Extiende Persona (herencia). Tiene su propio usuario asociado
 * para autenticación, más datos propios de su perfil profesional.
 */
public class Veterinario extends Persona {

    private int    usuarioId;
    private String especialidad;
    private String licencia;

    public Veterinario() {}

    public Veterinario(int id, int usuarioId, String nombre, String email,
                       String especialidad, String licencia) {
        super(id, nombre, email);
        this.usuarioId    = usuarioId;
        this.especialidad = especialidad;
        this.licencia     = licencia;
    }

    @Override
    public String getRol() { return "VETERINARIO"; }

    // ===== Getters y Setters =====
    public int getUsuarioId()                    { return usuarioId; }
    public void setUsuarioId(int usuarioId)      { this.usuarioId = usuarioId; }

    public String getEspecialidad()                    { return especialidad; }
    public void setEspecialidad(String especialidad)   { this.especialidad = especialidad; }

    public String getLicencia()                { return licencia; }
    public void setLicencia(String licencia)   { this.licencia = licencia; }

    @Override
    public String toString() {
        return "Dr. " + nombre + " | " + especialidad + " | Lic: " + licencia;
    }
}
