package com.huellassanas.model;

/**
 * Clase abstracta base para todas las personas del sistema.
 * Aplica HERENCIA y ABSTRACCIÓN: define el contrato común
 * sin implementar detalles específicos de cada subclase.
 */
public abstract class Persona {

    protected int    id;
    protected String nombre;
    protected String email;

    public Persona() {}

    public Persona(int id, String nombre, String email) {
        this.id     = id;
        this.nombre = nombre;
        this.email  = email;
    }

    // ===== Método abstracto: polimorfismo en acción =====
    /**
     * Cada subclase debe describir su rol en el sistema.
     * Permite tratar objetos distintos de forma uniforme.
     */
    public abstract String getRol();

    // ===== Getters y Setters (Encapsulamiento) =====
    public int getId()               { return id; }
    public void setId(int id)        { this.id = id; }

    public String getNombre()              { return nombre; }
    public void setNombre(String nombre)   { this.nombre = nombre; }

    public String getEmail()               { return email; }
    public void setEmail(String email)     { this.email = email; }

    @Override
    public String toString() {
        return "[" + getRol() + "] " + nombre + " <" + email + ">";
    }
}
