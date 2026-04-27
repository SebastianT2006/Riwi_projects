package com.hotelnova.controller;

import com.hotelnova.dao.GuestDAO;
import com.hotelnova.exception.HotelNovaException;
import com.hotelnova.model.entity.Guest;
import com.hotelnova.util.AppLogger;
import com.hotelnova.view.View;

import java.util.List;
import java.util.Optional;
import java.util.logging.Logger;

public class GuestController {

    private static final Logger LOG = AppLogger.get();

    private final View view;
    private final GuestDAO  guestDAO;

    private static final String[] MENU_OPTIONS = {
        "Listar todos los huespedes",
        "Listar huespedes activos",
        "Buscar por documento",
        "Registrar huesped",
        "Actualizar huesped",
        "Activar / Desactivar huesped",
        "Volver al menu principal"
    };

    public GuestController(View view, GuestDAO guestDAO) {
        this.view     = view;
        this.guestDAO = guestDAO;
    }

    public void run() {
        boolean running = true;
        while (running) {
            int choice = view.showOptionMenu(MENU_OPTIONS, "Gestión de Huespedes");
            switch (choice) {
                case 1 -> listAll();
                case 2 -> listActive();
                case 3 -> findByDocument();
                case 4 -> registerGuest();
                case 5 -> updateGuest();
                case 6 -> toggleActive();
                case 7, -1 -> running = false;
                default -> view.showError("Opción no válida.");
            }
        }
    }

    public void listAll() {
        List<Guest> guests = guestDAO.findAll();
        if (guests.isEmpty()) { view.showMessage("No hay huespedes registrados."); return; }
        view.showMessage(formatGuests(guests));
    }

    public void listActive() {
        List<Guest> guests = guestDAO.findActive();
        if (guests.isEmpty()) { view.showMessage("No hay huespedes activos."); return; }
        view.showMessage(formatGuests(guests));
    }

    public void findByDocument() {
        String doc = view.askInput("Numero de documento:");
        guestDAO.findByDocumentId(doc).ifPresentOrElse(
                g -> view.showMessage(formatGuest(g)),
                () -> view.showError("No se encontró huesped con documento: " + doc)
        );
    }

    public void registerGuest() {
        try {
            String doc       = view.askInput("Numero de documento:");
            String firstName = view.askInput("Nombres:");
            String lastName  = view.askInput("Apellidos:");
            String email     = view.askInput("Correo electrónico:");
            String phone     = view.askInput("Telefono (opcional):");

            if (doc.isBlank() || firstName.isBlank() || lastName.isBlank() || email.isBlank()) {
                view.showError("Documento, nombre, apellido y correo son obligatorios.");
                return;
            }
            if (guestDAO.findByDocumentId(doc).isPresent()) {
                view.showError("Ya existe un huesped con el documento: " + doc);
                return;
            }

            Guest guest = new Guest(0, doc, firstName, lastName, email, phone, true);
            guestDAO.save(guest);
            view.showMessage("Huesped registrado con ID: " + guest.getId());
        } catch (Exception e) {
            LOG.severe("Error registering guest: " + e.getMessage());
            view.showError("Error al registrar huesped: " + e.getMessage());
        }
    }

    public void updateGuest() {
        try {
            String idStr = view.askInput("ID del huesped a actualizar:");
            int id = Integer.parseInt(idStr.trim());
            Optional<Guest> opt = guestDAO.findById(id);
            if (opt.isEmpty()) { view.showError("Huesped no encontrado: ID " + id); return; }

            Guest g = opt.get();
            String fn = view.askInput("Nombres [" + g.getFirstName() + "]:");
            String ln = view.askInput("Apellidos [" + g.getLastName() + "]:");
            String em = view.askInput("Correo [" + g.getEmail() + "]:");
            String ph = view.askInput("Telefono [" + g.getPhone() + "]:");

            if (!fn.isBlank()) g.setFirstName(fn);
            if (!ln.isBlank()) g.setLastName(ln);
            if (!em.isBlank()) g.setEmail(em);
            if (!ph.isBlank()) g.setPhone(ph);

            boolean ok = guestDAO.update(g);
            view.showMessage(ok ? "Huesped actualizado." : "No se pudo actualizar.");
        } catch (NumberFormatException e) {
            view.showError("ID inválido.");
        }
    }

    public void toggleActive() {
        try {
            String idStr = view.askInput("ID del huesped:");
            int id = Integer.parseInt(idStr.trim());
            Optional<Guest> opt = guestDAO.findById(id);
            if (opt.isEmpty()) { view.showError("Huesped no encontrado: ID " + id); return; }

            Guest g = opt.get();
            String accion = g.isActive() ? "desactivar" : "activar";
            String estado  = g.isActive() ? "ACTIVO" : "INACTIVO";

            if (!view.confirm(String.format(
                    "El huesped '%s' está actualmente %s.\n¿Desea %s este huesped?",
                    g.getFullName(), estado, accion))) return;

            g.setActive(!g.isActive());
            boolean ok = guestDAO.update(g);
            view.showMessage(ok
                    ? "Huesped " + (g.isActive() ? "activado" : "desactivado") + " correctamente."
                    : "No se pudo actualizar el huesped.");
        } catch (NumberFormatException e) {
            view.showError("ID inválido.");
        }
    }

    private String formatGuests(List<Guest> guests) {
        StringBuilder sb = new StringBuilder("─── Huespedes ───\n\n");
        sb.append(String.format("%-5s %-12s %-25s %-25s %-8s%n",
                "ID", "Documento", "Nombre Completo", "Email", "Activo"));
        sb.append("─".repeat(78)).append("\n");
        for (Guest g : guests) {
            sb.append(String.format("%-5d %-12s %-25s %-25s %-8s%n",
                    g.getId(), g.getDocumentId(), g.getFullName(),
                    g.getEmail(), g.isActive() ? "Sí" : "No"));
        }
        return sb.toString();
    }

    private String formatGuest(Guest g) {
        return String.format(
                "ID: %d%nDocumento: %s%nNombre: %s%nEmail: %s%nTelefono: %s%nActivo: %s",
                g.getId(), g.getDocumentId(), g.getFullName(),
                g.getEmail(), g.getPhone(), g.isActive() ? "Sí" : "No");
    }
}
