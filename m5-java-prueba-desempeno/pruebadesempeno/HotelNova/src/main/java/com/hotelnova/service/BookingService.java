package com.hotelnova.service;

import com.hotelnova.model.entity.Booking;

import java.time.LocalDate;
import java.util.List;

/**
 * Business logic for bookings.
 * All validations required by the specs are declared here.
 */
public interface BookingService {

    /**
     * Creates a new booking applying all business validations:
     * - Guest must be active
     * - Room must be available
     * - checkIn must be before checkOut
     * - No overlapping bookings for the same room
     * Calculates total cost including tax (IVA from config.properties).
     */
    Booking createBooking(int roomId, int guestId, int userId,
                          LocalDate checkIn, LocalDate checkOut);

    /**
     * Performs check-out for an ACTIVE booking.
     * Throws CheckOutWithoutCheckInException if the booking is not ACTIVE.
     */
    boolean checkOut(int bookingId);

    List<Booking> getActiveBookings();
    List<Booking> getAll();

    /**
     * Calculates stay cost: nights × pricePerNight × (1 + taxRate)
     */
    double calculateCost(double pricePerNight, LocalDate checkIn, LocalDate checkOut);
}
