package com.hotelnova.controller;

import com.hotelnova.exception.HotelNovaException;
import com.hotelnova.model.entity.Booking;
import com.hotelnova.model.entity.User;
import com.hotelnova.service.BookingService;
import com.hotelnova.util.AppLogger;
import com.hotelnova.util.CsvExporter;
import com.hotelnova.view.View;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.logging.Logger;

public class BookingController {

    private static final Logger LOG = AppLogger.get();

    private final View view;
    private final BookingService bookingService;
    private final User          loggedUser;

    private static final String[] MENU_OPTIONS = {
        "Ver reservas activas",
        "Crear nueva reserva",
        "Realizar check-out",
        "Exportar reservas a CSV",
        "Volver al menu principal"
    };

    public BookingController(View view, BookingService bookingService, User loggedUser) {
        this.view           = view;
        this.bookingService = bookingService;
        this.loggedUser     = loggedUser;
    }

    public void run() {
        boolean running = true;
        while (running) {
            int choice = view.showOptionMenu(MENU_OPTIONS, "Gestión de Reservas");
            switch (choice) {
                case 1 -> listActiveBookings();
                case 2 -> createBooking();
                case 3 -> performCheckOut();
                case 4 -> exportToCsv();
                case 5, -1 -> running = false;
                default -> view.showError("Opción no válida.");
            }
        }
    }

    public void listActiveBookings() {
        List<Booking> bookings = bookingService.getActiveBookings();
        if (bookings.isEmpty()) {
            view.showMessage("No hay reservas activas actualmente.");
            return;
        }
        StringBuilder sb = new StringBuilder("─── Reservas Activas ───\n\n");
        for (Booking b : bookings) {
            sb.append(String.format("ID: %d | Habitación: %d | Huesped: %d\n",
                    b.getId(), b.getRoomId(), b.getGuestId()));
            sb.append(String.format("  Check-in: %s | Check-out: %s\n", b.getCheckIn(), b.getCheckOut()));
            sb.append(String.format("  Total: $%.2f\n\n", b.getTotalCost()));
        }
        view.showMessage(sb.toString());
    }

    public void createBooking() {
        try {
            String roomInput  = view.askInput("ID de la habitación:");
            String guestInput = view.askInput("ID del huesped:");
            String checkInStr = view.askInput("Fecha de check-in (YYYY-MM-DD):");
            String checkOutStr= view.askInput("Fecha de check-out (YYYY-MM-DD):");

            int       roomId   = Integer.parseInt(roomInput.trim());
            int       guestId  = Integer.parseInt(guestInput.trim());
            LocalDate checkIn  = LocalDate.parse(checkInStr.trim());
            LocalDate checkOut = LocalDate.parse(checkOutStr.trim());

            Booking booking = bookingService.createBooking(
                    roomId, guestId, loggedUser.getId(), checkIn, checkOut);

            view.showMessage(String.format(
                    "Reserva creada exitosamente.\n\nID: %d\nCheck-in: %s\nCheck-out: %s\nCosto total: $%.2f",
                    booking.getId(), booking.getCheckIn(), booking.getCheckOut(), booking.getTotalCost()));

        } catch (NumberFormatException e) {
            view.showError("ID inválido. Por favor ingrese un numero entero.");
        } catch (DateTimeParseException e) {
            view.showError("Formato de fecha inválido. Use YYYY-MM-DD (ej: 2025-06-15).");
        } catch (HotelNovaException e) {
            LOG.warning("Business validation error: " + e.getMessage());
            view.showError(e.getMessage());
        }
    }

    public void performCheckOut() {
        try {
            String input = view.askInput("ID de la reserva para check-out:");
            int bookingId = Integer.parseInt(input.trim());

            if (!view.confirm("¿Confirmar check-out de la reserva #" + bookingId + "?")) return;

            boolean ok = bookingService.checkOut(bookingId);
            if (ok) {
                view.showMessage("Check-out realizado correctamente. Habitación disponible.");
            } else {
                view.showError("No se pudo realizar el check-out.");
            }
        } catch (NumberFormatException e) {
            view.showError("ID inválido.");
        } catch (HotelNovaException e) {
            LOG.warning("Check-out error: " + e.getMessage());
            view.showError(e.getMessage());
        }
    }

    public void exportToCsv() {
        try {
            String path = CsvExporter.exportActiveBookings(bookingService.getActiveBookings());
            view.showMessage("Reservas exportadas en:\n" + path);
        } catch (Exception e) {
            view.showError("Error al exportar: " + e.getMessage());
        }
    }
}
