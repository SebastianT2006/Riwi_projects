package com.hotelnova.service.impl;

import com.hotelnova.config.AppConfig;
import com.hotelnova.dao.BookingDAO;
import com.hotelnova.dao.GuestDAO;
import com.hotelnova.dao.RoomDAO;
import com.hotelnova.exception.*;
import com.hotelnova.model.entity.Booking;
import com.hotelnova.model.entity.Guest;
import com.hotelnova.model.entity.Room;
import com.hotelnova.model.enums.BookingStatus;
import com.hotelnova.model.enums.RoomStatus;
import com.hotelnova.service.BookingService;
import com.hotelnova.util.AppLogger;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.logging.Logger;

public class BookingServiceImpl implements BookingService {

    private static final Logger LOG = AppLogger.get();

    private final BookingDAO    bookingDAO;
    private final RoomDAO       roomDAO;
    private final GuestDAO      guestDAO;
    private final double        taxRate;

    public BookingServiceImpl(BookingDAO bookingDAO, RoomDAO roomDAO, GuestDAO guestDAO) {
        this.bookingDAO = bookingDAO;
        this.roomDAO    = roomDAO;
        this.guestDAO   = guestDAO;
        this.taxRate    = AppConfig.getInstance().getTaxRate();
    }

    @Override
    public Booking createBooking(int roomId, int guestId, int userId,
                                 LocalDate checkIn, LocalDate checkOut) {

        // 1. Validate dates
        if (checkIn == null || checkOut == null || !checkIn.isBefore(checkOut)) {
            throw new InvalidBookingDateException(
                    "La fecha de check-in debe ser anterior a la de check-out.");
        }

        // 2. Guest must be active
        Guest guest = guestDAO.findById(guestId)
                .orElseThrow(() -> new HotelNovaException("Huesped no encontrado: ID " + guestId));
        if (!guest.isActive()) {
            throw new GuestInactiveException(guest.getFullName());
        }

        // 3. Room must exist and be available
        Room room = roomDAO.findById(roomId)
                .orElseThrow(() -> new HotelNovaException("Habitación no encontrada: ID " + roomId));
        if (room.getStatus() != RoomStatus.AVAILABLE) {
            throw new RoomNotAvailableException(room.getRoomNumber());
        }

        // 4. No overlapping bookings
        if (bookingDAO.hasOverlap(roomId, checkIn, checkOut, 0)) {
            throw new OverlappingBookingException(room.getRoomNumber());
        }

        // 5. Calculate total cost with tax
        double total = calculateCost(room.getPricePerNight(), checkIn, checkOut);

        Booking booking = new Booking(0, roomId, guestId, userId,
                checkIn, checkOut, BookingStatus.ACTIVE, total);

        Booking saved = bookingDAO.save(booking);
        LOG.info(String.format("Booking created: id=%d, room=%s, guest=%s, total=%.2f",
                saved.getId(), room.getRoomNumber(), guest.getFullName(), total));
        return saved;
    }

    @Override
    public boolean checkOut(int bookingId) {
        Booking booking = bookingDAO.findById(bookingId)
                .orElseThrow(() -> new HotelNovaException("Reserva no encontrada: ID " + bookingId));

        if (booking.getStatus() != BookingStatus.ACTIVE) {
            throw new CheckOutWithoutCheckInException(bookingId);
        }

        boolean result = bookingDAO.checkOut(bookingId);
        LOG.info("Check-out performed for booking: " + bookingId);
        return result;
    }

    @Override
    public List<Booking> getActiveBookings() {
        return bookingDAO.findActive();
    }

    @Override
    public List<Booking> getAll() {
        return bookingDAO.findAll();
    }

    @Override
    public double calculateCost(double pricePerNight, LocalDate checkIn, LocalDate checkOut) {
        long nights = ChronoUnit.DAYS.between(checkIn, checkOut);
        return nights * pricePerNight * (1 + taxRate);
    }
}
