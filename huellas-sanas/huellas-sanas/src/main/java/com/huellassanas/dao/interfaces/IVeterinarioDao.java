package com.huellassanas.dao.interfaces;

import com.huellassanas.model.Veterinario;

/**
 * Interfaz DAO específica para Veterinario.
 * Hereda el CRUD estándar de IDao<Veterinario>.
 */
public interface IVeterinarioDao extends IDao<Veterinario> {
    // El CRUD básico de IDao es suficiente por ahora.
    // Se pueden agregar métodos como findByEspecialidad() si el negocio lo requiere.
}
