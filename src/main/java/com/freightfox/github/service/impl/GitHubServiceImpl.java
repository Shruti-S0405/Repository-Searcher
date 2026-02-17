package com.freightfox.github.service.impl;

import com.freightfox.github.constants.AppConstants;
import com.freightfox.github.dto.ApiResponse;
import com.freightfox.github.dto.GitHubSearchRequest;
import com.freightfox.github.dto.GitHubSearchResponse;
import com.freightfox.github.dto.RepositoryResponse;
import com.freightfox.github.entity.Repository;
import com.freightfox.github.exception.GitHubApiException;
import com.freightfox.github.exception.ResourceNotFoundException;
import com.freightfox.github.repository.RepositoryRepository;
import com.freightfox.github.service.GitHubService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Implementation of GitHubService interface.
 * This class contains the business logic for searching and managing GitHub repositories.
 * 
 * Design Pattern:
 * - Service implementation pattern
 * - Constructor-based dependency injection (RECOMMENDED over setter injection)
 * 
 * Why Constructor Injection?
 * 1. Immutability: Dependencies are final and cannot be changed after construction
 * 2. Mandatory Dependencies: Ensures all required dependencies are provided
 * 3. Testability: Easy to create instances in unit tests
 * 4. Thread Safety: Final fields are thread-safe
 * 5. No Reflection: Can be instantiated without reflection
 * 
 * When to use Setter Injection?
 * - Optional dependencies (rare in modern Spring applications)
 * - Circular dependencies (should be avoided by redesign)
 * 
 * Transaction Management:
 * - @Transactional ensures ACID properties for database operations
 * - Automatic rollback on unchecked exceptions
 * 
 * @author FreightFox
 * @version 1.0.0
 */
@Service
@Slf4j
public class GitHubServiceImpl implements GitHubService {

    // Dependencies injected via constructor (BEST PRACTICE)
    private final RestTemplate restTemplate;
    private final RepositoryRepository repositoryRepository;

    /**
     * Constructor-based dependency injection.
     * Spring automatically injects dependencies when @Service is used.
     * 
     * @param restTemplate RestTemplate for HTTP calls
     * @param repositoryRepository Repository for database operations
     */
    public GitHubServiceImpl(RestTemplate restTemplate, RepositoryRepository repositoryRepository) {
        this.restTemplate = restTemplate;
        this.repositoryRepository = repositoryRepository;
    }

    /**
     * {@inheritDoc}
     * 
     * This method:
     * 1. Builds GitHub API URL with search parameters
     * 2. Makes HTTP GET request to GitHub API
     * 3. Processes response and extracts repository details
     * 4. Saves or updates repositories in database
     * 5. Returns saved repositories as response
     * 
     * Error Handling:
     * - Validates input parameters
     * - Handles GitHub API failures
     * - Manages duplicate entries (upsert logic)
     */
    @Override
    @Transactional
    public ApiResponse<List<RepositoryResponse>> searchAndSaveRepositories(GitHubSearchRequest request) {
        log.info("Searching GitHub repositories with query: {}, language: {}, sort: {}", 
                request.getQuery(), request.getLanguage(), request.getSort());

        // Validate input
        validateSearchRequest(request);

        // Build GitHub API URL
        String apiUrl = buildGitHubApiUrl(request);
        log.debug("GitHub API URL: {}", apiUrl);

        try {
            // Call GitHub API
            GitHubSearchResponse gitHubResponse = restTemplate.getForObject(
                    apiUrl, 
                    GitHubSearchResponse.class
            );

            if (gitHubResponse == null || gitHubResponse.getItems() == null) {
                log.warn("Empty response from GitHub API");
                return ApiResponse.success(
                        AppConstants.SUCCESS_REPOSITORIES_FETCHED,
                        List.of(),
                        0L
                );
            }

            log.info("Found {} repositories from GitHub API", gitHubResponse.getTotalCount());

            // Process and save repositories
            List<Repository> savedRepositories = gitHubResponse.getItems().stream()
                    .map(this::saveOrUpdateRepository)
                    .collect(Collectors.toList());

            // Convert to DTOs
            List<RepositoryResponse> responses = savedRepositories.stream()
                    .map(this::convertToResponse)
                    .collect(Collectors.toList());

            log.info("Successfully saved {} repositories", responses.size());

            return ApiResponse.success(
                    AppConstants.SUCCESS_REPOSITORIES_FETCHED,
                    responses,
                    (long) responses.size()
            );

        } catch (Exception ex) {
            log.error("Error calling GitHub API: {}", ex.getMessage(), ex);
            throw new GitHubApiException(AppConstants.ERROR_GITHUB_API_FAILURE, ex);
        }
    }

    /**
     * {@inheritDoc}
     * 
     * This method:
     * 1. Validates filter parameters
     * 2. Builds sort criteria based on sort parameter
     * 3. Queries database with filters
     * 4. Returns filtered and sorted results
     */
    @Override
    @Transactional(readOnly = true)
    public ApiResponse<List<RepositoryResponse>> getStoredRepositories(
            String language, 
            Integer minStars, 
            String sort) {
        
        log.info("Retrieving stored repositories with language: {}, minStars: {}, sort: {}", 
                language, minStars, sort);

        // Validate and set defaults
        Integer minStarsValue = (minStars == null || minStars < 0) ? 0 : minStars;
        String sortField = validateAndGetSortField(sort);

        // Build sort criteria
        Sort sortCriteria = buildSortCriteria(sortField);

        // Query database
        List<Repository> repositories;
        
        if (language != null && !language.isBlank()) {
            repositories = repositoryRepository.findByLanguageAndStarsCountGreaterThanEqual(
                    language, 
                    minStarsValue, 
                    sortCriteria
            );
        } else {
            repositories = repositoryRepository.findByStarsCountGreaterThanEqual(
                    minStarsValue, 
                    sortCriteria
            );
        }

        log.info("Found {} repositories matching criteria", repositories.size());

        // Convert to DTOs
        List<RepositoryResponse> responses = repositories.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());

        return ApiResponse.success(
                AppConstants.SUCCESS_REPOSITORIES_RETRIEVED,
                responses,
                (long) responses.size()
        );
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(readOnly = true)
    public RepositoryResponse getRepositoryById(Long id) {
        log.info("Fetching repository with ID: {}", id);

        Repository repository = repositoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        AppConstants.ERROR_REPOSITORY_NOT_FOUND + id
                ));

        return convertToResponse(repository);
    }

    /**
     * Save or update repository in database.
     * If repository with same GitHub ID exists, update it; otherwise create new.
     * This implements upsert logic to avoid duplicates.
     * 
     * @param item GitHub repository item from API
     * @return Saved repository entity
     */
    private Repository saveOrUpdateRepository(GitHubSearchResponse.GitHubRepositoryItem item) {
        // Check if repository already exists
        Optional<Repository> existingRepo = repositoryRepository.findByGithubId(item.getId());

        Repository repository;
        if (existingRepo.isPresent()) {
            // Update existing repository
            repository = existingRepo.get();
            log.debug("Updating existing repository: {}", item.getName());
        } else {
            // Create new repository
            repository = new Repository();
            repository.setGithubId(item.getId());
            log.debug("Creating new repository: {}", item.getName());
        }

        // Set/update fields
        repository.setName(item.getName());
        repository.setDescription(item.getDescription());
        repository.setOwner(item.getOwner().getLogin());
        repository.setLanguage(item.getLanguage());
        repository.setStarsCount(item.getStargazersCount());
        repository.setForksCount(item.getForksCount());
        repository.setLastUpdated(parseDateTime(item.getUpdatedAt()));

        return repositoryRepository.save(repository);
    }

    /**
     * Convert entity to DTO response.
     * 
     * @param repository Repository entity
     * @return RepositoryResponse DTO
     */
    private RepositoryResponse convertToResponse(Repository repository) {
        return RepositoryResponse.builder()
                .id(repository.getId())
                .githubId(repository.getGithubId())
                .name(repository.getName())
                .description(repository.getDescription())
                .owner(repository.getOwner())
                .language(repository.getLanguage())
                .starsCount(repository.getStarsCount())
                .forksCount(repository.getForksCount())
                .lastUpdated(repository.getLastUpdated())
                .createdAt(repository.getCreatedAt())
                .updatedAt(repository.getUpdatedAt())
                .build();
    }

    /**
     * Build GitHub API URL with search parameters.
     * 
     * @param request Search request
     * @return Complete API URL
     */
    private String buildGitHubApiUrl(GitHubSearchRequest request) {
        // Build search query
        StringBuilder queryBuilder = new StringBuilder(request.getQuery());
        if (request.getLanguage() != null && !request.getLanguage().isBlank()) {
            queryBuilder.append("+language:").append(request.getLanguage());
        }

        // Build URL with parameters
        return UriComponentsBuilder
                .fromHttpUrl(AppConstants.GITHUB_API_BASE_URL + AppConstants.GITHUB_SEARCH_REPOSITORIES_PATH)
                .queryParam(AppConstants.GITHUB_API_QUERY_PARAM, queryBuilder.toString())
                .queryParam(AppConstants.GITHUB_API_SORT_PARAM, request.getSort())
                .queryParam(AppConstants.GITHUB_API_ORDER_PARAM, AppConstants.GITHUB_API_ORDER_DESC)
                .queryParam(AppConstants.GITHUB_API_PER_PAGE_PARAM, AppConstants.GITHUB_API_DEFAULT_PER_PAGE)
                .build()
                .toUriString();
    }

    /**
     * Validate search request parameters.
     * 
     * @param request Search request
     * @throws IllegalArgumentException if validation fails
     */
    private void validateSearchRequest(GitHubSearchRequest request) {
        if (request.getQuery() == null || request.getQuery().isBlank()) {
            throw new IllegalArgumentException(AppConstants.ERROR_INVALID_QUERY);
        }

        String sort = request.getSort();
        if (!AppConstants.SORT_BY_STARS.equals(sort) && 
            !AppConstants.SORT_BY_FORKS.equals(sort) && 
            !AppConstants.SORT_BY_UPDATED.equals(sort)) {
            throw new IllegalArgumentException(AppConstants.ERROR_INVALID_SORT);
        }
    }

    /**
     * Validate and get sort field with default.
     * 
     * @param sort Sort field
     * @return Validated sort field
     */
    private String validateAndGetSortField(String sort) {
        if (sort == null || sort.isBlank()) {
            return AppConstants.SORT_BY_STARS;
        }

        if (!AppConstants.SORT_BY_STARS.equals(sort) && 
            !AppConstants.SORT_BY_FORKS.equals(sort) && 
            !AppConstants.SORT_BY_UPDATED.equals(sort)) {
            throw new IllegalArgumentException(AppConstants.ERROR_INVALID_SORT);
        }

        return sort;
    }

    /**
     * Build JPA Sort criteria based on sort field.
     * 
     * @param sortField Sort field (stars, forks, or updated)
     * @return Sort criteria
     */
    private Sort buildSortCriteria(String sortField) {
        return switch (sortField) {
            case AppConstants.SORT_BY_FORKS -> Sort.by(Sort.Direction.DESC, "forksCount");
            case AppConstants.SORT_BY_UPDATED -> Sort.by(Sort.Direction.DESC, "lastUpdated");
            default -> Sort.by(Sort.Direction.DESC, "starsCount");
        };
    }

    /**
     * Parse ISO 8601 datetime string to LocalDateTime.
     * 
     * @param dateTimeStr DateTime string from GitHub API
     * @return LocalDateTime object
     */
    private LocalDateTime parseDateTime(String dateTimeStr) {
        if (dateTimeStr == null || dateTimeStr.isBlank()) {
            return LocalDateTime.now();
        }

        try {
            return LocalDateTime.parse(
                    dateTimeStr,
                    DateTimeFormatter.ISO_DATE_TIME
            );
        } catch (Exception ex) {
            log.warn("Failed to parse datetime: {}, using current time", dateTimeStr);
            return LocalDateTime.now();
        }
    }
}
