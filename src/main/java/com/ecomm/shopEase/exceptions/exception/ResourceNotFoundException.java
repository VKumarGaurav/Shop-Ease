package com.ecomm.shopEase.exceptions.exception;

/**
 * Thrown when a requested resource (e.g., Product, User) is not found.
 */
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message, String requestURI) {
        super(message);
    }
}
