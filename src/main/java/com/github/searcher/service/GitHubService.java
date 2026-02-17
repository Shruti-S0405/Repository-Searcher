package com.github.searcher.service;

import com.github.searcher.dto.ApiResponse;
import com.github.searcher.dto.GitHubSearchRequest;
import com.github.searcher.dto.RepositoryResponse;

import java.util.List;

/**
 * Service interface for GitHub Repository operations.
 * This interface defines the contract for business logic related to GitHub repositories.
 * 
 * Design Pattern:
 * - Interface-based programming for loose coupling
 * - Service layer pattern to separate business logic from controllers
 * 
 * Best Practice:
 * - Always program to an interface, not an implementation
 * - Enables easy mocking for unit tests
 * - Allows for multiple implementations if needed
 * - Facilitates dependency injection
 * 
 * Why Interface?
 * 1. Loose Coupling: Controller depends on interface, not concrete implementation
 * 2. Testability: Easy to mock for unit testing
 * 3. Flexibility: Can swap implementations without changing controller code
 * 4. SOLID Principles: Follows Dependency Inversion Principle
 * 
 * Service interface for GitHub operations
 * @version 1.0.0
 */
public interface GitHubService {

    /**
     * Search GitHub repositories and store results in database.
     * This method fetches repositories from GitHub API based on search criteria
     * and stores them in PostgreSQL database.
     * 
     * @param request Search request containing query, language, and sort parameters
     * @return ApiResponse containing list of saved repositories
     */
    ApiResponse<List<RepositoryResponse>> searchAndSaveRepositories(GitHubSearchRequest request);

    /**
     * Retrieve stored repositories from database with optional filters.
     * This method fetches repositories from local database with filtering and sorting.
     * 
     * @param language Programming language filter (optional)
     * @param minStars Minimum stars count filter (optional, defaults to 0)
     * @param sort Sort field (stars, forks, or updated)
     * @return ApiResponse containing list of repositories
     */
    ApiResponse<List<RepositoryResponse>> getStoredRepositories(
            String language,
            Integer minStars,
            String sort
    );

    /**
     * Get repository by ID.
     * 
     * @param id Repository ID
     * @return RepositoryResponse
     */
    RepositoryResponse getRepositoryById(Long id);
}
