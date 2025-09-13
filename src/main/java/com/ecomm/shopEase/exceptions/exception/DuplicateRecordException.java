package com.ecomm.shopEase.exceptions.exception;

/**
 * Thrown when a record already exists (e.g., duplicate email).
 */

public class DuplicateRecordException extends RuntimeException {
    private final String requestURI;

    public DuplicateRecordException(String message, String requestURI) {
        super(message);
        this.requestURI= requestURI;
    }
}