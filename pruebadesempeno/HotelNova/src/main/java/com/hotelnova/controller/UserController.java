package com.hotelnova.controller;

import com.hotelnova.dao.UserDAO;
import com.hotelnova.model.entity.User;
import com.hotelnova.model.enums.UserRole;
import com.hotelnova.util.AppLogger;
import com.hotelnova.view.View;
import org.mindrot.jbcrypt.BCrypt;
import java.util.List;
import java.util.Optional;
import java.util.logging.Logger;

public class UserController {

    private static final Logger LOG = AppLogger.get();

    private final View view;
    private final UserDAO   userDAO;

    private static final String[] MENU_OPTIONS = {
        "Listar usuarios",
        "Registrar usuario",
        "Activar / Desactivar usuario (toggle)",
        "Volver al menu principal"
    };

    public UserController(View view, UserDAO userDAO) {
        this.view    = view;
        this.userDAO = userDAO;
    }

    /**
     * Shows login dialog and returns the authenticated User, or empty if failed.
     */


public Optional<User> login() {
    for (int attempt = 1; attempt <= 3; attempt++) {
        String username = view.askInput("Usuario:");
        String password = view.askInput("Contraseña:");

        Optional<User> userOpt = userDAO.findByUsername(username);

        if (userOpt.isPresent()) {
            User user = userOpt.get();

        if (!user.isActive()) {
        view.showError("El usuario está desactivado.");
        return Optional.empty();
        }

            // Comparación con BCrypt
            if (BCrypt.checkpw(password, user.getPassword())) {
                view.showMessage("Bienvenido, " + user.getFullName() + " (" + user.getRole() + ")");
                return Optional.of(user);
            }
        }

        view.showError("Credenciales incorrectas. Intento " + attempt + " de 3.");
    }
    return Optional.empty();
}

    public void run() {
        boolean running = true;
        while (running) {
            int choice = view.showOptionMenu(MENU_OPTIONS, "Gestión de Usuarios");
            switch (choice) {
                case 1 -> listAll();
                case 2 -> registerUser();
                case 3 -> toggleActive();
                case 4, -1 -> running = false;
                default -> view.showError("Opción no válida.");
            }
        }
    }

    public void listAll() {
        List<User> users = userDAO.findAll();
        if (users.isEmpty()) { view.showMessage("No hay usuarios registrados."); return; }
        StringBuilder sb = new StringBuilder("─── Usuarios del Sistema ───\n\n");
        sb.append(String.format("%-5s %-15s %-25s %-15s %-8s%n",
                "ID", "Username", "Nombre", "Rol", "Activo"));
        sb.append("─".repeat(70)).append("\n");
        for (User u : users) {
            sb.append(String.format("%-5d %-15s %-25s %-15s %-8s%n",
                    u.getId(), u.getUsername(), u.getFullName(),
                    u.getRole(), u.isActive() ? "Sí" : "No"));
        }
        view.showMessage(sb.toString());
    }

    public void registerUser() {
        String username = view.askInput("Nombre de usuario:");
        String password = view.askInput("Contraseña:");
        String fullName = view.askInput("Nombre completo:");
        int roleIdx = view.showOptionMenu(new String[]{"ADMIN", "RECEPTIONIST"}, "Rol") - 1;
        if (roleIdx < 0) return;

        if (username.isBlank() || password.isBlank() || fullName.isBlank()) {
            view.showError("Todos los campos son obligatorios.");
            return;
        }
        if (userDAO.findByUsername(username).isPresent()) {
            view.showError("Ya existe un usuario con ese nombre: " + username);
            return;
        }
        String hashedPassword = BCrypt.hashpw(password, BCrypt.gensalt());

        User user = new User(0, username, hashedPassword, fullName,
                UserRole.values()[roleIdx], true);
        userDAO.save(user);
        view.showMessage(" Usuario registrado con ID: " + user.getId());
    }

    public void toggleActive() {
        try {
            String idStr = view.askInput("ID del usuario:");
            int id = Integer.parseInt(idStr.trim());
            Optional<User> opt = userDAO.findById(id);
            if (opt.isEmpty()) { view.showError("Usuario no encontrado."); return; }

            User u = opt.get();
            String accion = u.isActive() ? "desactivar" : "activar";
            String estado = u.isActive() ? "ACTIVO" : "INACTIVO";

            if (!view.confirm(String.format(
                    "El usuario '%s' está actualmente %s.\n¿Desea %s este usuario?",
                    u.getUsername(), estado, accion))) return;

            u.setActive(!u.isActive());
            userDAO.update(u);
            view.showMessage("Usuario " + (u.isActive() ? "activado" : "desactivado") + " correctamente.");
        } catch (NumberFormatException e) {
            view.showError("ID inválido.");
        }
    }
}
