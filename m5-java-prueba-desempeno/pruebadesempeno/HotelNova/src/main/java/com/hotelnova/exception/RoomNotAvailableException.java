package com.hotelnova.exception;
public class RoomNotAvailableException extends HotelNovaException {
    public RoomNotAvailableException(String roomNumber) {
        super("La habitación " + roomNumber + " no está disponible para las fechas seleccionadas.");
    }
}
