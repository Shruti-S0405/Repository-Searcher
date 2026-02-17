package com.freightfox.github.exception;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Standard Error Response structure.
 * This class provides a consistent error response format across all API endpoints.
 * 
 * Design Pattern: Error Response DTO pattern for standardized error handling.
 * 
 * @author FreightFox
 * @version 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Error response structure")
public class ErrorResponse {

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @Schema(description = "Timestamp when error occurred", example = "2024-01-20T10:30:00")
    private LocalDateTime timestamp;

    @Schema(description = "HTTP status code", example = "400")
    private Integer status;

    @Schema(description = "Error type", example = "Bad Request")
    private String error;

    @Schema(description = "Error message", example = "Query parameter is required")
    private String message;

    @Schema(description = "API path where error occurred", example = "/api/github/search")
    private String path;

    @Schema(description = "Validation errors (if any)")
    private List<ValidationError> validationErrors;

    /**
     * Inner class for validation error details
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ValidationError {
        private String field;
        private String message;
    }

    /**
     * Create error response with basic details
     * 
     * @param status HTTP status code
     * @param error Error type
     * @param message Error message
     * @param path Request path
     * @return ErrorResponse instance
     */
    public static ErrorResponse of(Integer status, String error, String message, String path) {
        return ErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(status)
                .error(error)
                .message(message)
                .path(path)
                .build();
    }

    /**
     * Create error response with validation errors
     * 
     * @param status HTTP status code
     * @param error Error type
     * @param message Error message
     * @param path Request path
     * @param validationErrors List of validation errors
     * @return ErrorResponse instance
     */
    public static ErrorResponse of(Integer status, String error, String message, String path, 
                                   List<ValidationError> validationErrors) {
        return ErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(status)
                .error(error)
                .message(message)
                .path(path)
                .validationErrors(validationErrors)
                .build();
    }
}
