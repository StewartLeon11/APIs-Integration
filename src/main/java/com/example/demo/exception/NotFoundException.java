package com.example.demo.exception;

/** Se lanza cuando una criptomoneda o moneda fiat no existe o no está soportada. */
public class NotFoundException extends RuntimeException {

    public NotFoundException(String message) {
        super(message);
    }
}
