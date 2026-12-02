package com.example.libreria.exception;

public class CopiaAlreadyExistsException extends RuntimeException {
    public CopiaAlreadyExistsException(String message) {
        super(message);
    }
}
