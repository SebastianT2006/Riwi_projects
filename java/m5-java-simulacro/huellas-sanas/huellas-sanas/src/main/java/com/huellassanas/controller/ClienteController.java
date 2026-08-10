package com.huellassanas.controller;

import com.huellassanas.model.Cliente;
import com.huellassanas.service.ClienteService;

import java.util.List;
import java.util.Optional;

/**
 * Controlador de Clientes (dueños de mascotas).
 */
public class ClienteController {

    private final ClienteService clienteService;

    public ClienteController(ClienteService clienteService) {
        this.clienteService = clienteService;
    }

    public Cliente guardar(Cliente c)                  { return clienteService.guardar(c); }
    public List<Cliente> listarTodos()                 { return clienteService.listarTodos(); }
    public List<Cliente> buscarPorNombre(String n)     { return clienteService.buscarPorNombre(n); }
    public Optional<Cliente> buscarPorId(int id)       { return clienteService.buscarPorId(id); }
    public boolean actualizar(Cliente c)               { return clienteService.actualizar(c); }
    public boolean eliminar(int id)                    { return clienteService.eliminar(id); }
}
