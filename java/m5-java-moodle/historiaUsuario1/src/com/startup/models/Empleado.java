package com.startup.models;

public record Empleado(String nombre, int id, double salarioBase, boolean esRemoto) {
    // El record ya incluye equals, hashCode y toString automáticamente
    
}