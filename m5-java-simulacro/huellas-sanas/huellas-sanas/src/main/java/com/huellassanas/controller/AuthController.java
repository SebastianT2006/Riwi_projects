package com.huellassanas.controller;

import com.huellassanas.model.Usuario;
import com.huellassanas.service.AuthService;

/**
 * Controlador de Autenticación.
 *
 * Controlador AGNÓSTICO: no sabe si la petición viene de consola o Swing.
 * Tanto ConsoleView como la ventana de login de Swing llaman a este mismo
 * controlador, evidenciando el desacoplamiento total del patrón MVC.
 */
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /**
     * Delega el login al servicio y retorna el usuario autenticado.
     * @throws IllegalArgumentException si las credenciales son incorrectas
     */
    public Usuario login(String email, String password) {
        return authService.login(email, password);
    }

    public void cerrarSesion() {
        authService.cerrarSesion();
    }

    public Usuario getSesionActual() {
        return authService.getSesionActual();
    }

    public boolean haySesionActiva() {
        return authService.haySesionActiva();
    }
}
