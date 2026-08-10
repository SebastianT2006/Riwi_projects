package com.huellassanas.model;

/**
 * Modelo Cliente: el dueño de una o más mascotas.
 * Extiende Persona (herencia) con datos de contacto adicionales.
 */
public class Cliente extends Persona {

    private String apellido;
    private String telefono;
    private String direccion;

    public Cliente() {}

    public Cliente(int id, String nombre, String apellido, String telefono,
                   String email, String direccion) {
        super(id, nombre, email);
        this.apellido  = apellido;
        this.telefono  = telefono;
        this.direccion = direccion;
    }

    @Override
    public String getRol() { return "CLIENTE"; }

    public String getNombreCompleto() { return nombre + " " + apellido; }

    // ===== Getters y Setters =====
    public String getApellido()              { return apellido; }
    public void setApellido(String apellido) { this.apellido = apellido; }

    public String getTelefono()              { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    public String getDireccion()               { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }
}
