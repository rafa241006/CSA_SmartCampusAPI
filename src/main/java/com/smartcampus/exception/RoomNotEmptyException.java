package com.smartcampus.exception;

/**
 * Thrown when a DELETE is attempted on a Room that still has sensors.
 * Maps to HTTP 409 Conflict.
 */
public class RoomNotEmptyException extends RuntimeException {
    public RoomNotEmptyException(String message) {
        super(message);
    }
}
