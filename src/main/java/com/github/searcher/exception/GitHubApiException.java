package com.github.searcher.exception;

/**
 * Custom exception for GitHub API related errors.
 * This exception is thrown when there are issues communicating with GitHub API.
 * 
 * Design Pattern: Custom exception extending RuntimeException for unchecked exception handling.
 * 
 * Exception for GitHub API errors
 * @version 1.0.0
 */
public class GitHubApiException extends RuntimeException {

    /**
     * Constructs a new GitHubApiException with the specified detail message.
     * 
     * @param message the detail message
     */
    public GitHubApiException(String message) {
        super(message);
    }

    /**
     * Constructs a new GitHubApiException with the specified detail message and cause.
     * 
     * @param message the detail message
     * @param cause the cause of the exception
     */
    public GitHubApiException(String message, Throwable cause) {
        super(message, cause);
    }
}
