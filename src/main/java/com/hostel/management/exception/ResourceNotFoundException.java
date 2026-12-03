package com.hostel.management.exception;

/**
 * ResourceNotFoundException
 *
 * Thrown when a requested entity (Student, Room, or FeePayment) does not exist.
 * Mapped to HTTP 404 Not Found in GlobalExceptionHandler.
 */
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
