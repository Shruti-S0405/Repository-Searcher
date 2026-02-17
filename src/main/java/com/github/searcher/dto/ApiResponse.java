package com.github.searcher.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Generic API Response wrapper.
 * This class provides a consistent response structure for all API endpoints.
 * 
 * Design Pattern: API Response wrapper pattern for consistent response structure.
 * 
 * Generic API response wrapper
 * @version 1.0.0
 * @param <T> Type of data being returned
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Generic API response wrapper")
public class ApiResponse<T> {

    @Schema(description = "Response message", example = "Repositories fetched successfully")
    private String message;

    @Schema(description = "Response data")
    private T data;

    @Schema(description = "Total count of items (for list responses)", example = "10")
    private Long totalCount;

    /**
     * Create a success response with data
     * 
     * @param message Response message
     * @param data Response data
     * @param <T> Data type
     * @return ApiResponse instance
     */
    public static <T> ApiResponse<T> success(String message, T data) {
        return ApiResponse.<T>builder()
                .message(message)
                .data(data)
                .build();
    }

    /**
     * Create a success response with data and count
     * 
     * @param message Response message
     * @param data Response data
     * @param totalCount Total count
     * @param <T> Data type
     * @return ApiResponse instance
     */
    public static <T> ApiResponse<T> success(String message, T data, Long totalCount) {
        return ApiResponse.<T>builder()
                .message(message)
                .data(data)
                .totalCount(totalCount)
                .build();
    }
}
