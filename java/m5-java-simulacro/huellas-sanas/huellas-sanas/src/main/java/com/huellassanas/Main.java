package com.huellassanas;

import com.huellassanas.controller.*;
import com.huellassanas.dao.impl.*;
import com.huellassanas.service.*;
import com.huellassanas.view.console.ConsoleView;
import com.huellassanas.view.swing.LoginFrame;

import javax.swing.*;

/**
 * Punto de entrada de la aplicación.
 *
 * Aquí se ensamblan (cablean) todas las capas MVC:
 *   DAOs → Services → Controllers → Views
 *
 * Ninguna capa inferior conoce a la superior. La vista
 * solo ve controladores; los controladores solo ven servicios;
 * los servicios solo ven DAOs.
 *
 * Para cambiar entre consola y escritorio, modifica el
 * argumento al ejecutar:
 *   mvn exec:java -Dexec.args="console"   → Vista consola
 *   mvn exec:java                          → Vista Swing (por defecto)
 */
public class Main {

    public static void main(String[] args) {

        // ===== 1. CAPA DAO =====
        var usuarioDao    = new UsuarioDaoImpl();
        var clienteDao    = new ClienteDaoImpl();
        var mascotaDao    = new MascotaDaoImpl();
        var citaDao       = new CitaDaoImpl();
        var veterinarioDao = new VeterinarioDaoImpl();
        var historialDao  = new HistorialMedicoDaoImpl();

        // ===== 2. CAPA SERVICE =====
        var authService        = new AuthService(usuarioDao);
        var clienteService     = new ClienteService(clienteDao);
        var mascotaService     = new MascotaService(mascotaDao, citaDao);
        var citaService        = new CitaService(citaDao);
        var veterinarioService = new VeterinarioService(veterinarioDao);
        var historialService   = new HistorialMedicoService(historialDao);

        // ===== 3. CAPA CONTROLLER (agnósticos de vista) =====
        var authCtrl        = new AuthController(authService);
        var clienteCtrl     = new ClienteController(clienteService);
        var mascotaCtrl     = new MascotaController(mascotaService);
        var citaCtrl        = new CitaController(citaService);
        var veterinarioCtrl = new VeterinarioController(veterinarioService);
        var historialCtrl   = new HistorialMedicoController(historialService);

        // ===== 4. SELECCIÓN DE VISTA =====
        boolean modoConsola = args.length > 0 && args[0].equalsIgnoreCase("console");
         modoConsola = true; // Forzar modo consola para pruebas rápidas (comentar para usar Swing)
        if (modoConsola) {
            // Vista de consola: mismo núcleo, diferente vista
            new ConsoleView(authCtrl, clienteCtrl, mascotaCtrl, citaCtrl, historialCtrl).iniciar();
        } else {
            // Vista Swing
            SwingUtilities.invokeLater(() ->
                new LoginFrame(authCtrl, clienteCtrl, mascotaCtrl, citaCtrl, historialCtrl)
            );
        }
    }
}
