package com.hotelnova.controller;

import com.hotelnova.exception.HotelNovaException;
import com.hotelnova.model.entity.Room;
import com.hotelnova.model.enums.RoomStatus;
import com.hotelnova.model.enums.RoomType;
import com.hotelnova.service.RoomService;
import com.hotelnova.util.AppLogger;
import com.hotelnova.util.CsvExporter;
import com.hotelnova.view.View;

import java.util.List;
import java.util.Optional;
import java.util.logging.Logger;

public class RoomController {

    private static final Logger LOG = AppLogger.get();

    private final View view;
    private final RoomService roomService;

    private static final String[] MENU_OPTIONS = {
        "Listar todas las habitaciones",
        "Ver habitaciones disponibles",
        "Crear habitación",
        "Actualizar habitación",
        "Eliminar habitación",
        "Exportar habitaciones a CSV",
        "Volver al menu principal"
    };

    private static final String[] ROOM_TYPES   = {"SINGLE", "DOUBLE", "SUITE"};
    private static final String[] ROOM_STATUSES= {"AVAILABLE", "OCCUPIED", "MAINTENANCE"};

    public RoomController(View view, RoomService roomService) {
        this.view        = view;
        this.roomService = roomService;
    }

    public void run() {
        boolean running = true;
        while (running) {
            int choice = view.showOptionMenu(MENU_OPTIONS, "Gestión de Habitaciones");
            switch (choice) {
                case 1 -> listAll();
                case 2 -> listAvailable();
                case 3 -> createRoom();
                case 4 -> updateRoom();
                case 5 -> deleteRoom();
                case 6 -> exportToCsv();
                case 7, -1 -> running = false;
                default -> view.showError("Opción no válida.");
            }
        }
    }

    public void listAll() {
        List<Room> rooms = roomService.findAll();
        if (rooms.isEmpty()) { view.showMessage("No hay habitaciones registradas."); return; }
        view.showMessage(formatRooms(rooms, "Todas las Habitaciones"));
    }

    public void listAvailable() {
        List<Room> rooms = roomService.findAvailable();
        if (rooms.isEmpty()) { view.showMessage("No hay habitaciones disponibles en este momento."); return; }
        view.showMessage(formatRooms(rooms, "Habitaciones Disponibles"));
    }

    public void createRoom() {
        try {
            String number = view.askInput("Numero de habitación:");
            if (number.isBlank()) { view.showError("El numero de habitación es obligatorio."); return; }

            int typeIdx = view.showOptionMenu(ROOM_TYPES, "Tipo de habitación") - 1;
            if (typeIdx < 0) return;

            String priceStr = view.askInput("Precio por noche ($):");
            double price    = Double.parseDouble(priceStr.trim());

            String desc = view.askInput("Descripción (opcional):");

            Room room = new Room(0, number, RoomType.values()[typeIdx],
                    price, RoomStatus.AVAILABLE, desc);
            Room saved = roomService.createRoom(room);

            view.showMessage("Habitación creada con ID: " + saved.getId());
        } catch (NumberFormatException e) {
            view.showError("Precio inválido.");
        } catch (HotelNovaException e) {
            LOG.warning("Room creation error: " + e.getMessage());
            view.showError(e.getMessage());
        }
    }

    public void updateRoom() {
        try {
            String idStr = view.askInput("ID de la habitación a actualizar:");
            int id = Integer.parseInt(idStr.trim());
            Optional<Room> opt = roomService.findById(id);
            if (opt.isEmpty()) { view.showError("Habitación no encontrada: ID " + id); return; }

            Room room = opt.get();

            String number = view.askInput("Nuevo numero [" + room.getRoomNumber() + "]:");
            if (!number.isBlank()) room.setRoomNumber(number);

            int typeIdx = view.showOptionMenu(ROOM_TYPES, "Nuevo tipo [" + room.getType() + "]") - 1;
            if (typeIdx >= 0) room.setType(RoomType.values()[typeIdx]);

            String priceStr = view.askInput("Nuevo precio [" + room.getPricePerNight() + "]:");
            if (!priceStr.isBlank()) room.setPricePerNight(Double.parseDouble(priceStr.trim()));

            int statusIdx = view.showOptionMenu(ROOM_STATUSES, "Nuevo estado [" + room.getStatus() + "]") - 1;
            if (statusIdx >= 0) room.setStatus(RoomStatus.values()[statusIdx]);

            boolean ok = roomService.updateRoom(room);
            view.showMessage(ok ? "Habitación actualizada." : "No se pudo actualizar.");
        } catch (NumberFormatException e) {
            view.showError("Valor inválido.");
        } catch (HotelNovaException e) {
            view.showError(e.getMessage());
        }
    }

    public void deleteRoom() {
        try {
            String idStr = view.askInput("ID de la habitación a eliminar:");
            int id = Integer.parseInt(idStr.trim());
            if (!view.confirm("¿Confirmar eliminación de habitación ID " + id + "?")) return;
            boolean ok = roomService.deleteRoom(id);
            view.showMessage(ok ? "Habitación eliminada." : "No se encontró la habitación.");
        } catch (NumberFormatException e) {
            view.showError("ID inválido.");
        }
    }

    public void exportToCsv() {
        try {
            String path = CsvExporter.exportRooms(roomService.findAll());
            view.showMessage("Habitaciones exportadas en:\n" + path);
        } catch (Exception e) {
            view.showError("Error al exportar: " + e.getMessage());
        }
    }

    private String formatRooms(List<Room> rooms, String title) {
        StringBuilder sb = new StringBuilder("─── " + title + " ───\n\n");
        sb.append(String.format("%-5s %-8s %-8s %-12s %-12s%n",
                "ID", "Numero", "Tipo", "Precio/Noche", "Estado"));
        sb.append("─".repeat(50)).append("\n");
        for (Room r : rooms) {
            sb.append(String.format("%-5d %-8s %-8s %-12.2f %-12s%n",
                    r.getId(), r.getRoomNumber(), r.getType(),
                    r.getPricePerNight(), r.getStatus()));
        }
        return sb.toString();
    }
}
