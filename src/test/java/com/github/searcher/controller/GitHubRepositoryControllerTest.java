package com.github.searcher.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.searcher.constants.AppConstants;
import com.github.searcher.dto.ApiResponse;
import com.github.searcher.dto.GitHubSearchRequest;
import com.github.searcher.dto.RepositoryResponse;
import com.github.searcher.exception.GitHubApiException;
import com.github.searcher.exception.ResourceNotFoundException;
import com.github.searcher.service.GitHubService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Unit tests for GitHubRepositoryController.
 * This test class uses MockMvc to test REST endpoints without starting the full server.
 * 
 * Testing Strategy:
 * - Use @WebMvcTest for controller layer testing
 * - Mock service layer with @MockBean
 * - Test HTTP request/response handling
 * - Verify status codes and response bodies
 * - Test validation and error handling
 * 
 * Test class for GitHubRepositoryController
 * @version 1.0.0
 */
@WebMvcTest(GitHubRepositoryController.class)
@DisplayName("GitHubRepositoryController Unit Tests")
class GitHubRepositoryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private GitHubService gitHubService;

    private RepositoryResponse repositoryResponse;
    private ApiResponse<List<RepositoryResponse>> apiResponse;

    @BeforeEach
    void setUp() {
        repositoryResponse = RepositoryResponse.builder()
                .id(1L)
                .githubId(123456L)
                .name("test-repo")
                .description("Test repository")
                .owner("testuser")
                .language("Java")
                .starsCount(450)
                .forksCount(120)
                .lastUpdated(LocalDateTime.now())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        apiResponse = ApiResponse.success(
                AppConstants.SUCCESS_REPOSITORIES_FETCHED,
                Arrays.asList(repositoryResponse),
                1L
        );
    }

    @Test
    @DisplayName("Should search GitHub repositories successfully")
    void testSearchGitHubRepositories_Success() throws Exception {
        // Given
        GitHubSearchRequest request = GitHubSearchRequest.builder()
                .query("spring boot")
                .language("Java")
                .sort("stars")
                .build();

        when(gitHubService.searchAndSaveRepositories(any(GitHubSearchRequest.class)))
                .thenReturn(apiResponse);

        // When & Then
        mockMvc.perform(post(AppConstants.API_BASE_PATH + AppConstants.SEARCH_ENDPOINT)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value(AppConstants.SUCCESS_REPOSITORIES_FETCHED))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data[0].name").value("test-repo"))
                .andExpect(jsonPath("$.data[0].language").value("Java"))
                .andExpect(jsonPath("$.totalCount").value(1));

        verify(gitHubService, times(1)).searchAndSaveRepositories(any(GitHubSearchRequest.class));
    }

    @Test
    @DisplayName("Should return 400 when query is blank")
    void testSearchGitHubRepositories_BlankQuery() throws Exception {
        // Given
        GitHubSearchRequest request = GitHubSearchRequest.builder()
                .query("")
                .language("Java")
                .sort("stars")
                .build();

        // When & Then
        mockMvc.perform(post(AppConstants.API_BASE_PATH + AppConstants.SEARCH_ENDPOINT)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"));

        verify(gitHubService, never()).searchAndSaveRepositories(any(GitHubSearchRequest.class));
    }

    @Test
    @DisplayName("Should return 400 when sort pattern is invalid")
    void testSearchGitHubRepositories_InvalidSort() throws Exception {
        // Given
        GitHubSearchRequest request = GitHubSearchRequest.builder()
                .query("spring boot")
                .language("Java")
                .sort("invalid")
                .build();

        // When & Then
        mockMvc.perform(post(AppConstants.API_BASE_PATH + AppConstants.SEARCH_ENDPOINT)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        verify(gitHubService, never()).searchAndSaveRepositories(any(GitHubSearchRequest.class));
    }

    @Test
    @DisplayName("Should return 502 when GitHub API fails")
    void testSearchGitHubRepositories_GitHubApiException() throws Exception {
        // Given
        GitHubSearchRequest request = GitHubSearchRequest.builder()
                .query("spring boot")
                .language("Java")
                .sort("stars")
                .build();

        when(gitHubService.searchAndSaveRepositories(any(GitHubSearchRequest.class)))
                .thenThrow(new GitHubApiException(AppConstants.ERROR_GITHUB_API_FAILURE));

        // When & Then
        mockMvc.perform(post(AppConstants.API_BASE_PATH + AppConstants.SEARCH_ENDPOINT)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadGateway())
                .andExpect(jsonPath("$.status").value(502))
                .andExpect(jsonPath("$.error").value("Bad Gateway"));

        verify(gitHubService, times(1)).searchAndSaveRepositories(any(GitHubSearchRequest.class));
    }

    @Test
    @DisplayName("Should retrieve stored repositories successfully")
    void testGetStoredRepositories_Success() throws Exception {
        // Given
        ApiResponse<List<RepositoryResponse>> response = ApiResponse.success(
                AppConstants.SUCCESS_REPOSITORIES_RETRIEVED,
                Arrays.asList(repositoryResponse),
                1L
        );

        when(gitHubService.getStoredRepositories(anyString(), anyInt(), anyString()))
                .thenReturn(response);

        // When & Then
        mockMvc.perform(get(AppConstants.API_BASE_PATH + AppConstants.REPOSITORIES_ENDPOINT)
                        .param("language", "Java")
                        .param("minStars", "100")
                        .param("sort", "stars"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value(AppConstants.SUCCESS_REPOSITORIES_RETRIEVED))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data[0].language").value("Java"))
                .andExpect(jsonPath("$.totalCount").value(1));

        verify(gitHubService, times(1)).getStoredRepositories("Java", 100, "stars");
    }

    @Test
    @DisplayName("Should retrieve repositories without filters")
    void testGetStoredRepositories_NoFilters() throws Exception {
        // Given
        ApiResponse<List<RepositoryResponse>> response = ApiResponse.success(
                AppConstants.SUCCESS_REPOSITORIES_RETRIEVED,
                Arrays.asList(repositoryResponse),
                1L
        );

        when(gitHubService.getStoredRepositories(isNull(), anyInt(), anyString()))
                .thenReturn(response);

        // When & Then
        mockMvc.perform(get(AppConstants.API_BASE_PATH + AppConstants.REPOSITORIES_ENDPOINT))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value(AppConstants.SUCCESS_REPOSITORIES_RETRIEVED))
                .andExpect(jsonPath("$.data").isArray());

        verify(gitHubService, times(1)).getStoredRepositories(null, 0, "stars");
    }

    @Test
    @DisplayName("Should get repository by ID successfully")
    void testGetRepositoryById_Success() throws Exception {
        // Given
        when(gitHubService.getRepositoryById(1L)).thenReturn(repositoryResponse);

        // When & Then
        mockMvc.perform(get(AppConstants.API_BASE_PATH + AppConstants.REPOSITORIES_ENDPOINT + "/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("test-repo"))
                .andExpect(jsonPath("$.language").value("Java"))
                .andExpect(jsonPath("$.starsCount").value(450));

        verify(gitHubService, times(1)).getRepositoryById(1L);
    }

    @Test
    @DisplayName("Should return 404 when repository not found")
    void testGetRepositoryById_NotFound() throws Exception {
        // Given
        when(gitHubService.getRepositoryById(999L))
                .thenThrow(new ResourceNotFoundException(AppConstants.ERROR_REPOSITORY_NOT_FOUND + "999"));

        // When & Then
        mockMvc.perform(get(AppConstants.API_BASE_PATH + AppConstants.REPOSITORIES_ENDPOINT + "/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"));

        verify(gitHubService, times(1)).getRepositoryById(999L);
    }

    @Test
    @DisplayName("Should return health check response")
    void testHealthCheck() throws Exception {
        // When & Then
        mockMvc.perform(get(AppConstants.API_BASE_PATH + "/health"))
                .andExpect(status().isOk())
                .andExpect(content().string("GitHub Repository Searcher API is running!"));
    }

    @Test
    @DisplayName("Should handle search with only required fields")
    void testSearchGitHubRepositories_OnlyRequired() throws Exception {
        // Given
        GitHubSearchRequest request = GitHubSearchRequest.builder()
                .query("python")
                .build();

        when(gitHubService.searchAndSaveRepositories(any(GitHubSearchRequest.class)))
                .thenReturn(apiResponse);

        // When & Then
        mockMvc.perform(post(AppConstants.API_BASE_PATH + AppConstants.SEARCH_ENDPOINT)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());

        verify(gitHubService, times(1)).searchAndSaveRepositories(any(GitHubSearchRequest.class));
    }

    @Test
    @DisplayName("Should handle empty repository list")
    void testGetStoredRepositories_EmptyList() throws Exception {
        // Given
        ApiResponse<List<RepositoryResponse>> emptyResponse = ApiResponse.success(
                AppConstants.SUCCESS_REPOSITORIES_RETRIEVED,
                List.of(),
                0L
        );

        when(gitHubService.getStoredRepositories(anyString(), anyInt(), anyString()))
                .thenReturn(emptyResponse);

        // When & Then
        mockMvc.perform(get(AppConstants.API_BASE_PATH + AppConstants.REPOSITORIES_ENDPOINT)
                        .param("language", "Haskell")
                        .param("minStars", "1000"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data").isEmpty())
                .andExpect(jsonPath("$.totalCount").value(0));

        verify(gitHubService, times(1)).getStoredRepositories("Haskell", 1000, "stars");
    }

    @Test
    @DisplayName("Should handle internal server error")
    void testSearchGitHubRepositories_InternalError() throws Exception {
        // Given
        GitHubSearchRequest request = GitHubSearchRequest.builder()
                .query("spring boot")
                .build();

        when(gitHubService.searchAndSaveRepositories(any(GitHubSearchRequest.class)))
                .thenThrow(new RuntimeException("Unexpected error"));

        // When & Then
        mockMvc.perform(post(AppConstants.API_BASE_PATH + AppConstants.SEARCH_ENDPOINT)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500));

        verify(gitHubService, times(1)).searchAndSaveRepositories(any(GitHubSearchRequest.class));
    }
}
