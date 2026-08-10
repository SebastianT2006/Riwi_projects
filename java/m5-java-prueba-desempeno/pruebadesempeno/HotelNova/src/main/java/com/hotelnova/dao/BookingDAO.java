package com.hotelnova.dao;

import com.hotelnova.model.entity.Booking;

import java.time.LocalDate;
import java.util.List;

public interface BookingDAO extends GenericDAO<Booking, Integer> {
    List<Booking> findActive();
    List<Booking> findByGuestId(int guestId);
    List<Booking> findByRoomId(int roomId);

    /**
     * Checks if any ACTIVE booking overlaps the given date range for a room.
     * Used to prevent overlapping reservations.
     */
    boolean hasOverlap(int roomId, LocalDate checkIn, LocalDate checkOut, int excludeBookingId);

    /**
     * Performs check-out: sets booking status to CHECKED_OUT and room to AVAILABLE.
     * Executed inside a single transaction.
     */
    boolean checkOut(int bookingId);
}
