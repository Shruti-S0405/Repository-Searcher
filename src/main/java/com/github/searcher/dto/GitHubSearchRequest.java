package com.github.searcher.dto;

import com.github.searcher.constants.AppConstants;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Data Transfer Object for GitHub Repository Search Request.
 * This class represents the request payload for searching GitHub repositories.
 * 
 * Design Pattern: Uses DTO pattern to decouple API layer from business logic.
 * Validation: Uses Bean Validation (JSR-380) for input validation.
 * 
 * DTO for GitHub search request
 * @version 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Request payload for searching GitHub repositories")
public class GitHubSearchRequest {

    /**
     * Search query string (required).
     * Examples: "spring boot", "react", "machine learning"
     */
    @NotBlank(message = AppConstants.VALIDATION_QUERY_NOT_BLANK)
    @Schema(
        description = "Search query for repositories (e.g., 'spring boot', 'react')",
        example = "spring boot",
        required = true
    )
    private String query;

    /**
     * Programming language filter (optional).
     * Examples: "Java", "Python", "JavaScript"
     */
    @Schema(
        description = "Programming language to filter repositories (optional)",
        example = "Java"
    )
    private String language;

    /**
     * Sort field (optional, defaults to 'stars').
     * Valid values: stars, forks, updated
     */
    @Pattern(
        regexp = "^(stars|forks|updated)$",
        message = AppConstants.VALIDATION_SORT_PATTERN
    )
    @Schema(
        description = "Sort field (stars, forks, or updated)",
        example = "stars",
        allowableValues = {"stars", "forks", "updated"},
        defaultValue = "stars"
    )
    private String sort;

    /**
     * Get sort field with default value if null.
     * 
     * @return sort field or default 'stars'
     */
    public String getSort() {
        return (sort == null || sort.isBlank()) ? AppConstants.SORT_BY_STARS : sort;
    }
}
