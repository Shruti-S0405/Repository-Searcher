package com.github.searcher.controller;

import com.github.searcher.constants.AppConstants;
import com.github.searcher.dto.ApiResponse;
import com.github.searcher.dto.GitHubSearchRequest;
import com.github.searcher.dto.RepositoryResponse;
import com.github.searcher.service.GitHubService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for GitHub Repository operations.
 * This controller handles all HTTP requests related to GitHub repository search and retrieval.
 * 
 * Design Pattern:
 * - REST Controller pattern for RESTful API endpoints
 * - Constructor-based dependency injection (RECOMMENDED)
 * - Dependency on interface (GitHubService) not implementation
 * 
 * Best Practices Followed:
 * 1. API Naming Conventions:
 *    - Use nouns for resources (/repositories)
 *    - Use HTTP methods (GET, POST) for actions
 *    - Use kebab-case or camelCase consistently
 *    - Version APIs if needed (/api/v1/...)
 * 
 * 2. RESTful Principles:
 *    - POST for creating/searching (non-idempotent)
 *    - GET for retrieving (idempotent)
 *    - Proper HTTP status codes (200, 400, 404, 500)
 * 
 * 3. Layered Architecture:
 *    - Controller: Handles HTTP requests/responses
 *    - Service: Contains business logic
 *    - Repository: Handles data access
 *    - Entity: Represents database tables
 *    - DTO: Data transfer between layers
 * 
 * 4. Separation of Concerns:
 *    - Controller doesn't contain business logic
 *    - Controller delegates to service layer
 *    - Service interface used for loose coupling
 * 
 * Why use interface (GitHubService) instead of direct implementation?
 * - Loose coupling: Controller depends on abstraction
 * - Testability: Easy to mock service in controller tests
 * - Flexibility: Can swap implementations
 * - SOLID principles: Dependency Inversion Principle
 * 
 * REST Controller for GitHub repository operations
 * @version 1.0.0
 */
@RestController
@RequestMapping(AppConstants.API_BASE_PATH)
@Tag(name = "GitHub Repository API", description = "APIs for searching and managing GitHub repositories")
@Slf4j
public class GitHubRepositoryController {

    // Dependency on interface, not implementation (BEST PRACTICE)
    private final GitHubService gitHubService;

    /**
     * Constructor-based dependency injection.
     * Spring automatically injects GitHubService implementation.
     * 
     * Why Constructor Injection over Setter Injection?
     * 1. Immutability: Dependencies are final
     * 2. Mandatory: Ensures all dependencies are provided
     * 3. Thread-safe: Final fields are inherently thread-safe
     * 4. Testability: Easy to instantiate in tests
     * 5. No @Autowired needed (implicit in Spring 4.3+)
     * 
     * @param gitHubService Service for GitHub operations
     */
    public GitHubRepositoryController(GitHubService gitHubService) {
        this.gitHubService = gitHubService;
    }

    /**
     * Search GitHub repositories and store results.
     * 
     * API Specification:
     * - Endpoint: POST /api/github/search
     * - Request Body: { "query": "spring boot", "language": "Java", "sort": "stars" }
     * - Response: 200 OK with list of repositories
     * 
     * This endpoint:
     * 1. Validates request payload using @Valid
     * 2. Calls GitHub API to search repositories
     * 3. Stores results in PostgreSQL database
     * 4. Returns saved repositories
     * 
     * @param request Search request containing query, language, and sort parameters
     * @return ResponseEntity with list of repositories
     */
    @PostMapping(AppConstants.SEARCH_ENDPOINT)
    @Operation(
        summary = "Search GitHub repositories",
        description = "Searches GitHub repositories based on query criteria and stores results in database. " +
                     "If a repository already exists (based on GitHub ID), it will be updated instead of duplicated."
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Repositories fetched and saved successfully",
            content = @Content(schema = @Schema(implementation = ApiResponse.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400",
            description = "Invalid request parameters",
            content = @Content(schema = @Schema(implementation = com.github.searcher.exception.ErrorResponse.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "502",
            description = "GitHub API error",
            content = @Content(schema = @Schema(implementation = com.github.searcher.exception.ErrorResponse.class))
        )
    })
    public ResponseEntity<ApiResponse<List<RepositoryResponse>>> searchGitHubRepositories(
            @Valid @RequestBody GitHubSearchRequest request) {
        
        log.info("POST {} - Search GitHub repositories", AppConstants.API_BASE_PATH + AppConstants.SEARCH_ENDPOINT);
        log.debug("Request: {}", request);

        ApiResponse<List<RepositoryResponse>> response = gitHubService.searchAndSaveRepositories(request);

        log.info("Successfully processed search request, returned {} repositories", 
                response.getTotalCount());

        return ResponseEntity.ok(response);
    }

    /**
     * Retrieve stored repositories with optional filters.
     * 
     * API Specification:
     * - Endpoint: GET /api/github/repositories
     * - Query Parameters:
     *   - language (optional): Filter by programming language
     *   - minStars (optional): Filter by minimum stars count (default: 0)
     *   - sort (optional): Sort by stars, forks, or updated (default: stars)
     * - Response: 200 OK with list of repositories
     * 
     * Examples:
     * - GET /api/github/repositories
     * - GET /api/github/repositories?language=Java
     * - GET /api/github/repositories?language=Java&minStars=100&sort=stars
     * 
     * @param language Programming language filter (optional)
     * @param minStars Minimum stars count filter (optional, defaults to 0)
     * @param sort Sort field: stars, forks, or updated (optional, defaults to stars)
     * @return ResponseEntity with list of repositories
     */
    @GetMapping(AppConstants.REPOSITORIES_ENDPOINT)
    @Operation(
        summary = "Retrieve stored repositories",
        description = "Retrieves repositories from local database with optional filters for language, " +
                     "minimum stars count, and sort order."
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Repositories retrieved successfully",
            content = @Content(schema = @Schema(implementation = ApiResponse.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400",
            description = "Invalid filter parameters",
            content = @Content(schema = @Schema(implementation = com.github.searcher.exception.ErrorResponse.class))
        )
    })
    public ResponseEntity<ApiResponse<List<RepositoryResponse>>> getStoredRepositories(
            @Parameter(description = "Filter by programming language (e.g., Java, Python)")
            @RequestParam(required = false) String language,
            
            @Parameter(description = "Filter by minimum stars count (default: 0)")
            @RequestParam(required = false, defaultValue = "0") Integer minStars,
            
            @Parameter(description = "Sort by: stars, forks, or updated (default: stars)")
            @RequestParam(required = false, defaultValue = "stars") String sort) {
        
        log.info("GET {} - Retrieve stored repositories", AppConstants.API_BASE_PATH + AppConstants.REPOSITORIES_ENDPOINT);
        log.debug("Parameters: language={}, minStars={}, sort={}", language, minStars, sort);

        ApiResponse<List<RepositoryResponse>> response = gitHubService.getStoredRepositories(
                language, 
                minStars, 
                sort
        );

        log.info("Successfully retrieved {} repositories", response.getTotalCount());

        return ResponseEntity.ok(response);
    }

    /**
     * Get repository by ID.
     * 
     * API Specification:
     * - Endpoint: GET /api/github/repositories/{id}
     * - Path Variable: id - Repository ID
     * - Response: 200 OK with repository details
     * 
     * @param id Repository ID
     * @return ResponseEntity with repository details
     */
    @GetMapping(AppConstants.REPOSITORIES_ENDPOINT + "/{id}")
    @Operation(
        summary = "Get repository by ID",
        description = "Retrieves a specific repository by its database ID"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Repository found",
            content = @Content(schema = @Schema(implementation = RepositoryResponse.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404",
            description = "Repository not found",
            content = @Content(schema = @Schema(implementation = com.github.searcher.exception.ErrorResponse.class))
        )
    })
    public ResponseEntity<RepositoryResponse> getRepositoryById(
            @Parameter(description = "Repository ID")
            @PathVariable Long id) {
        
        log.info("GET {}/{} - Get repository by ID", AppConstants.API_BASE_PATH + AppConstants.REPOSITORIES_ENDPOINT, id);

        RepositoryResponse response = gitHubService.getRepositoryById(id);

        log.info("Successfully retrieved repository with ID: {}", id);

        return ResponseEntity.ok(response);
    }

    /**
     * Health check endpoint.
     * 
     * @return Simple health check response
     */
    @GetMapping("/health")
    @Operation(summary = "Health check", description = "Check if the API is running")
    public ResponseEntity<String> healthCheck() {
        return ResponseEntity.ok("GitHub Repository Searcher API is running!");
    }
}
