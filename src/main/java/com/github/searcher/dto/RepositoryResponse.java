package com.github.searcher.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Data Transfer Object for Repository Response.
 * This class represents the response payload for repository data.
 * 
 * Design Pattern: DTO pattern to decouple entity from API response.
 * 
 * DTO for repository response
 * @version 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Repository details response")
public class RepositoryResponse {

    @Schema(description = "Database ID", example = "1")
    private Long id;

    @Schema(description = "GitHub repository ID", example = "123456")
    private Long githubId;

    @Schema(description = "Repository name", example = "spring-boot-example")
    private String name;

    @Schema(description = "Repository description", example = "An example Spring Boot application")
    private String description;

    @Schema(description = "Repository owner", example = "user123")
    private String owner;

    @Schema(description = "Programming language", example = "Java")
    private String language;

    @Schema(description = "Stars count", example = "450")
    private Integer starsCount;

    @Schema(description = "Forks count", example = "120")
    private Integer forksCount;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @Schema(description = "Last updated timestamp", example = "2024-01-15T10:30:00")
    private LocalDateTime lastUpdated;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @Schema(description = "Created in database timestamp", example = "2024-01-20T14:45:00")
    private LocalDateTime createdAt;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @Schema(description = "Updated in database timestamp", example = "2024-01-20T14:45:00")
    private LocalDateTime updatedAt;
}
