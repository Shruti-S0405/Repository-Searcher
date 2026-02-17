package com.github.searcher.exception;

/**
 * Custom exception for resource not found errors.
 * This exception is thrown when a requested resource does not exist in the database.
 * 
 * Design Pattern: Custom exception extending RuntimeException for unchecked exception handling.
 * 
 * Exception for resource not found scenarios
 * @version 1.0.0
 */
public class ResourceNotFoundException extends RuntimeException {

    /**
     * Constructs a new ResourceNotFoundException with the specified detail message.
     * 
     * @param message the detail message
     */
    public ResourceNotFoundException(String message) {
        super(message);
    }

    /**
     * Constructs a new ResourceNotFoundException with the specified detail message and cause.
     * 
     * @param message the detail message
     * @param cause the cause of the exception
     */
    public ResourceNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
