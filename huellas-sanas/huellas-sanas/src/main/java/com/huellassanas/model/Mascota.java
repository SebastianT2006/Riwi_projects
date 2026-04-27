package com.huellassanas.model;

import java.time.LocalDate;

/**
 * Modelo Mascota: el paciente principal de la clínica.
 * Está asociada a un Cliente (dueño) mediante clienteId.
 */
public class Mascota {

    private int       id;
    private int       clienteId;
    private String    nombre;
    private String    especie;
    private String    raza;
    private LocalDate fechaNacimiento;
    private char      sexo;           // 'M' o 'F'

    // Dato denormalizado para facilitar las vistas (no se persiste)
    private String nombreCliente;

    public Mascota() {}

    public Mascota(int id, int clienteId, String nombre, String especie,
                   String raza, LocalDate fechaNacimiento, char sexo) {
        this.id              = id;
        this.clienteId       = clienteId;
        this.nombre          = nombre;
        this.especie         = especie;
        this.raza            = raza;
        this.fechaNacimiento = fechaNacimiento;
        this.sexo            = sexo;
    }

    // ===== Getters y Setters =====
    public int getId()                           { return id; }
    public void setId(int id)                    { this.id = id; }

    public int getClienteId()                    { return clienteId; }
    public void setClienteId(int clienteId)      { this.clienteId = clienteId; }

    public String getNombre()                    { return nombre; }
    public void setNombre(String nombre)         { this.nombre = nombre; }

    public String getEspecie()                   { return especie; }
    public void setEspecie(String especie)       { this.especie = especie; }

    public String getRaza()                      { return raza; }
    public void setRaza(String raza)             { this.raza = raza; }

    public LocalDate getFechaNacimiento()                    { return fechaNacimiento; }
    public void setFechaNacimiento(LocalDate fechaNacimiento){ this.fechaNacimiento = fechaNacimiento; }

    public char getSexo()                        { return sexo; }
    public void setSexo(char sexo)               { this.sexo = sexo; }

    public String getNombreCliente()                   { return nombreCliente; }
    public void setNombreCliente(String nombreCliente) { this.nombreCliente = nombreCliente; }

    @Override
    public String toString() {
        return nombre + " (" + especie + " - " + raza + ") | Dueño: " + nombreCliente;
    }
}
