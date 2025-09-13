package com.ecomm.shopEase.exceptions.exception;

/**
 * Thrown when invalid request data is passed to API.
 */
public class BadRequestException extends RuntimeException {
    public BadRequestException(String message) {
        super(message);
    }
}

