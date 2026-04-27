package com.huellassanas.controller;

import com.huellassanas.model.Veterinario;
import com.huellassanas.service.VeterinarioService;

import java.util.List;
import java.util.Optional;

/**
 * Controlador de Veterinarios.
 * Agnóstico de vista: consola y Swing usan exactamente el mismo controlador.
 */
public class VeterinarioController {

    private final VeterinarioService veterinarioService;

    public VeterinarioController(VeterinarioService veterinarioService) {
        this.veterinarioService = veterinarioService;
    }

    public Veterinario guardar(Veterinario v)          { return veterinarioService.guardar(v); }
    public List<Veterinario> listarTodos()             { return veterinarioService.listarTodos(); }
    public Optional<Veterinario> buscarPorId(int id)   { return veterinarioService.buscarPorId(id); }
    public boolean actualizar(Veterinario v)            { return veterinarioService.actualizar(v); }
    public boolean eliminar(int id)                     { return veterinarioService.eliminar(id); }
}
