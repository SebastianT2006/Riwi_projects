package com.hotelnova.exception;
public class OverlappingBookingException extends HotelNovaException {
    public OverlappingBookingException(String roomNumber) {
        super("Ya existe una reserva activa para la habitación " + roomNumber + " en esas fechas.");
    }
}
