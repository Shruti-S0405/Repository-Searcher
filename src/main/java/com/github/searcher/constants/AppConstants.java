package com.github.searcher.constants;

/**
 * Application-wide constants.
 * This class contains all hardcoded strings and constant values used throughout the application.
 * Following best practice of avoiding magic strings and numbers in code.
 * 
 * Application constants
 * @version 1.0.0
 */
public final class AppConstants {

    // Private constructor to prevent instantiation
    private AppConstants() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    // API Base Paths
    public static final String API_BASE_PATH = "/api/github";
    public static final String SEARCH_ENDPOINT = "/search";
    public static final String REPOSITORIES_ENDPOINT = "/repositories";

    // GitHub API Constants
    public static final String GITHUB_API_BASE_URL = "https://api.github.com";
    public static final String GITHUB_SEARCH_REPOSITORIES_PATH = "/search/repositories";
    public static final String GITHUB_API_QUERY_PARAM = "q";
    public static final String GITHUB_API_SORT_PARAM = "sort";
    public static final String GITHUB_API_ORDER_PARAM = "order";
    public static final String GITHUB_API_PER_PAGE_PARAM = "per_page";
    public static final Integer GITHUB_API_DEFAULT_PER_PAGE = 30;
    public static final String GITHUB_API_ORDER_DESC = "desc";

    // Sort Field Constants
    public static final String SORT_BY_STARS = "stars";
    public static final String SORT_BY_FORKS = "forks";
    public static final String SORT_BY_UPDATED = "updated";

    // Error Messages
    public static final String ERROR_INVALID_QUERY = "Search query cannot be null or empty";
    public static final String ERROR_INVALID_SORT = "Sort field must be one of: stars, forks, updated";
    public static final String ERROR_GITHUB_API_FAILURE = "Failed to fetch data from GitHub API";
    public static final String ERROR_REPOSITORY_NOT_FOUND = "Repository not found with ID: ";
    public static final String ERROR_INVALID_LANGUAGE = "Programming language cannot be null or empty";
    public static final String ERROR_INVALID_MIN_STARS = "Minimum stars count must be greater than or equal to 0";
    public static final String ERROR_DATABASE_OPERATION = "Database operation failed";
    public static final String ERROR_GENERIC = "An unexpected error occurred";

    // Success Messages
    public static final String SUCCESS_REPOSITORIES_FETCHED = "Repositories fetched and saved successfully";
    public static final String SUCCESS_REPOSITORIES_RETRIEVED = "Repositories retrieved successfully";

    // Validation Messages
    public static final String VALIDATION_QUERY_NOT_BLANK = "Query parameter is required and cannot be blank";
    public static final String VALIDATION_SORT_PATTERN = "Sort field must be one of: stars, forks, or updated";
    public static final String VALIDATION_MIN_STARS_MIN = "Minimum stars must be at least 0";

    // HTTP Headers
    public static final String HEADER_ACCEPT = "Accept";
    public static final String HEADER_USER_AGENT = "User-Agent";
    public static final String HEADER_VALUE_APPLICATION_JSON = "application/vnd.github.v3+json";
    public static final String HEADER_VALUE_USER_AGENT = "GitHub-Repository-Searcher";

    // DateTime Format
    public static final String DATE_TIME_FORMAT = "yyyy-MM-dd'T'HH:mm:ss'Z'";

    // Swagger Documentation
    public static final String SWAGGER_TITLE = "GitHub Repository Searcher API";
    public static final String SWAGGER_DESCRIPTION = "REST API for searching GitHub repositories and managing stored results";
    public static final String SWAGGER_VERSION = "1.0.0";
    public static final String SWAGGER_CONTACT_NAME = "Development Team";
    public static final String SWAGGER_CONTACT_EMAIL = "support@example.com";
}
