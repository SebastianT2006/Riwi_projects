package com.hotelnova.exception;
public class DuplicateRoomNumberException extends HotelNovaException {
    public DuplicateRoomNumberException(String roomNumber) {
        super("Ya existe una habitación con el numero: " + roomNumber);
    }
}
