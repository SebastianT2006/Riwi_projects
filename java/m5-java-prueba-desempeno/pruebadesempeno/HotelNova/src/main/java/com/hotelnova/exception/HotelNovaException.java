package com.hotelnova.exception;

/** Base class for all HotelNova business exceptions. */
public class HotelNovaException extends RuntimeException {
    public HotelNovaException(String message) { super(message); }
    public HotelNovaException(String message, Throwable cause) { super(message, cause); }
}
