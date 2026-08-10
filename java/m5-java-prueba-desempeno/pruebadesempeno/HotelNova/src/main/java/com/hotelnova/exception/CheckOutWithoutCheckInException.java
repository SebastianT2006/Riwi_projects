package com.hotelnova.exception;
public class CheckOutWithoutCheckInException extends HotelNovaException {
    public CheckOutWithoutCheckInException(int bookingId) {
        super("No se puede hacer check-out: la reserva #" + bookingId + " no tiene check-in activo.");
    }
}
