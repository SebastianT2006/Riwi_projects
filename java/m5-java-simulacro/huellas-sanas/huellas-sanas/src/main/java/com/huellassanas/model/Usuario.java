package com.huellassanas.model;

import java.time.LocalDateTime;

/**
 * Modelo Usuario: representa al personal que puede iniciar sesión.
 * Extiende Persona (herencia) y agrega autenticación y rol de acceso.
 */
public class Usuario extends Persona {

    public enum Rol { ADMIN, VETERINARIO, RECEPCIONISTA }

    private String        password;   // Almacenada como hash BCrypt
    private Rol           rol;
    private boolean       activo;
    private LocalDateTime creadoEn;

    public Usuario() {}

    public Usuario(int id, String nombre, String email, String password, Rol rol, boolean activo) {
        super(id, nombre, email);
        this.password = password;
        this.rol      = rol;
        this.activo   = activo;
    }

    // ===== Implementación del método abstracto =====
    @Override
    public String getRol() {
        return rol != null ? rol.name() : "SIN ROL";
    }

    // ===== Getters y Setters =====
    public String getPassword()                  { return password; }
    public void setPassword(String password)     { this.password = password; }

    public Rol getRolEnum()                      { return rol; }
    public void setRol(Rol rol)                  { this.rol = rol; }

    public boolean isActivo()                    { return activo; }
    public void setActivo(boolean activo)        { this.activo = activo; }

    public LocalDateTime getCreadoEn()           { return creadoEn; }
    public void setCreadoEn(LocalDateTime t)     { this.creadoEn = t; }
}
