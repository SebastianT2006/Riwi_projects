package com.hotelnova.util;

import com.hotelnova.config.AppConfig;
import com.hotelnova.model.entity.Booking;
import com.hotelnova.model.entity.Room;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.logging.Logger;

/**
 * Exports rooms and active bookings to CSV files.
 */
public class CsvExporter {

    private static final Logger LOG = AppLogger.get();
    private static final String DIR = AppConfig.getInstance().getCsvExportDir();

    private CsvExporter() {}

    public static String exportRooms(List<Room> rooms) {
        ensureDir();
        String filename = DIR + "rooms_" + timestamp() + ".csv";
        try (PrintWriter pw = new PrintWriter(new FileWriter(filename))) {
            pw.println("id,room_number,type,price_per_night,status,description");
            for (Room r : rooms) {
                pw.printf("%d,%s,%s,%.2f,%s,%s%n",
                        r.getId(), r.getRoomNumber(), r.getType(),
                        r.getPricePerNight(), r.getStatus(),
                        r.getDescription() != null ? r.getDescription().replace(",", ";") : "");
            }
            LOG.info("Rooms exported to: " + filename);
            return filename;
        } catch (IOException e) {
            LOG.severe("Error exporting rooms: " + e.getMessage());
            throw new RuntimeException("Error al exportar habitaciones", e);
        }
    }

    public static String exportActiveBookings(List<Booking> bookings) {
        ensureDir();
        String filename = DIR + "active_bookings_" + timestamp() + ".csv";
        try (PrintWriter pw = new PrintWriter(new FileWriter(filename))) {
            pw.println("id,room_id,guest_id,check_in,check_out,status,total_cost");
            for (Booking b : bookings) {
                pw.printf("%d,%d,%d,%s,%s,%s,%.2f%n",
                        b.getId(), b.getRoomId(), b.getGuestId(),
                        b.getCheckIn(), b.getCheckOut(),
                        b.getStatus(), b.getTotalCost());
            }
            LOG.info("Active bookings exported to: " + filename);
            return filename;
        } catch (IOException e) {
            LOG.severe("Error exporting bookings: " + e.getMessage());
            throw new RuntimeException("Error al exportar reservas", e);
        }
    }

    private static void ensureDir() {
        new File(DIR).mkdirs();
    }

    private static String timestamp() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
    }
}
