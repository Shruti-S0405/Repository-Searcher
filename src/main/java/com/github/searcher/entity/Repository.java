package com.github.searcher.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Entity class representing a GitHub Repository in the database.
 * This entity stores repository details fetched from GitHub API.
 * 
 * Design Pattern: Uses Builder pattern (via Lombok @Builder) for flexible object creation.
 * JPA Annotations: Proper mapping with unique constraint on githubId to prevent duplicates.
 * 
 * Entity class for Repository
 * @version 1.0.0
 */
@Entity
@Table(name = "repositories", indexes = {
    @Index(name = "idx_github_id", columnList = "github_id", unique = true),
    @Index(name = "idx_language", columnList = "language"),
    @Index(name = "idx_stars", columnList = "stars_count"),
    @Index(name = "idx_updated", columnList = "last_updated")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Repository {

    /**
     * Primary key - Auto-generated ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * GitHub repository ID - unique identifier from GitHub
     * Using unique constraint to prevent duplicate entries
     */
    @Column(name = "github_id", nullable = false, unique = true)
    private Long githubId;

    /**
     * Repository name
     */
    @Column(name = "name", nullable = false, length = 500)
    private String name;

    /**
     * Repository description
     */
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    /**
     * Repository owner/username
     */
    @Column(name = "owner", nullable = false, length = 255)
    private String owner;

    /**
     * Programming language
     */
    @Column(name = "language", length = 100)
    private String language;

    /**
     * Stars count
     */
    @Column(name = "stars_count", nullable = false)
    private Integer starsCount;

    /**
     * Forks count
     */
    @Column(name = "forks_count", nullable = false)
    private Integer forksCount;

    /**
     * Last updated timestamp from GitHub
     */
    @Column(name = "last_updated", nullable = false)
    private LocalDateTime lastUpdated;

    /**
     * Timestamp when record was created in our database
     */
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * Timestamp when record was last updated in our database
     */
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    /**
     * JPA callback method to set timestamps before persisting
     */
    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    /**
     * JPA callback method to update timestamp before updating
     */
    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}
