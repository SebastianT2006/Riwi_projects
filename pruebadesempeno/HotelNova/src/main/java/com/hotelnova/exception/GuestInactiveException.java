package com.hotelnova.exception;
public class GuestInactiveException extends HotelNovaException {
    public GuestInactiveException(String guestName) {
        super("El huesped '" + guestName + "' no está activo en el sistema.");
    }
}
