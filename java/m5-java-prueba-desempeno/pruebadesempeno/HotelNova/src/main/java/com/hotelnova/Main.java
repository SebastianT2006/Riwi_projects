package com.hotelnova;

import com.hotelnova.config.AppConfig;
import com.hotelnova.controller.BookingController;
import com.hotelnova.controller.GuestController;
import com.hotelnova.controller.RoomController;
import com.hotelnova.controller.UserController;
import com.hotelnova.dao.*;
import com.hotelnova.dao.impl.*;
import com.hotelnova.model.entity.User;
import com.hotelnova.model.enums.UserRole;
import com.hotelnova.service.BookingService;
import com.hotelnova.service.RoomService;
import com.hotelnova.service.impl.BookingServiceImpl;
import com.hotelnova.service.impl.RoomServiceImpl;
import com.hotelnova.util.AppLogger;
import com.hotelnova.view.ConsoleView;
import com.hotelnova.view.SwingView;
import com.hotelnova.view.View;

import java.util.Optional;
import java.util.logging.Logger;




public class Main {

    private static final Logger LOG = AppLogger.get();
    
    public static void main(String[] args) {

        AppConfig config = AppConfig.getInstance();
        LOG.info("Starting " + config.getAppName());

        View view = "console".equalsIgnoreCase(config.getViewType())
                ? new ConsoleView()
                : new SwingView();


        UserDAO    userDAO    = new UserDAOImpl();
        RoomDAO    roomDAO    = new RoomDAOImpl();
        GuestDAO   guestDAO   = new GuestDAOImpl();
        BookingDAO bookingDAO = new BookingDAOImpl();


        RoomService    roomService    = new RoomServiceImpl(roomDAO);
        BookingService bookingService = new BookingServiceImpl(bookingDAO, roomDAO, guestDAO);


        UserController userController = new UserController(view, userDAO);
        Optional<User> loggedUser = userController.login();

        if (loggedUser.isEmpty()) {
            view.showError("Acceso denegado. Demasiados intentos fallidos.");
            LOG.warning("Application closed after failed login attempts.");
            return;
        }

        User user = loggedUser.get();

        // ── Controllers ────────────────────────────────────────────
        RoomController    roomController    = new RoomController(view, roomService);
        GuestController   guestController   = new GuestController(view, guestDAO);
        BookingController bookingController = new BookingController(view, bookingService, user);

        // ── Main menu ──────────────────────────────────────────────
        String[] mainMenuOptions = buildMainMenu(user);
        boolean running = true;

        view.showMessage("Bienvenido al sistema " + config.getAppName() + "\nUsuario: " + user.getFullName());

        while (running) {
            int choice = view.showOptionMenu(mainMenuOptions, config.getAppName());
            if (choice == -1) break;

            if (user.getRole() == UserRole.ADMIN) {
                switch (choice) {
                    case 1 -> roomController.run();
                    case 2 -> guestController.run();
                    case 3 -> bookingController.run();
                    case 4 -> userController.run();
                    case 5 -> running = false;
                }
            } else {
                switch (choice) {
                    case 1 -> roomController.listAvailable();
                    case 2 -> guestController.run();
                    case 3 -> bookingController.run();
                    case 4 -> running = false;
                }
            }
        }

        view.showMessage("¡Hasta luego! Sesión cerrada.");
        LOG.info("Application closed by user: " + user.getUsername());
    }

    private static String[] buildMainMenu(User user) {
        if (user.getRole() == UserRole.ADMIN) {
            return new String[]{
                "Habitaciones",
                "Huespedes",
                "Reservas",
                "Usuarios",
                "Salir"
            };
        }
        return new String[]{
            "Ver habitaciones disponibles",
            "Huespedes",
            "Reservas",
            "Salir"
        };
    }
}
