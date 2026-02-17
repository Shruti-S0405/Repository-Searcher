package com.freightfox.github.service;

import com.freightfox.github.constants.AppConstants;
import com.freightfox.github.dto.ApiResponse;
import com.freightfox.github.dto.GitHubSearchRequest;
import com.freightfox.github.dto.GitHubSearchResponse;
import com.freightfox.github.dto.RepositoryResponse;
import com.freightfox.github.entity.Repository;
import com.freightfox.github.exception.GitHubApiException;
import com.freightfox.github.exception.ResourceNotFoundException;
import com.freightfox.github.repository.RepositoryRepository;
import com.freightfox.github.service.impl.GitHubServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for GitHubServiceImpl.
 * This test class provides comprehensive test coverage for all service methods.
 * 
 * Testing Strategy:
 * - Use Mockito for mocking dependencies
 * - Test happy paths and error scenarios
 * - Verify interactions with dependencies
 * - Use AssertJ for fluent assertions
 * 
 * @author FreightFox
 * @version 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("GitHubService Unit Tests")
class GitHubServiceImplTest {

    @Mock
    private RestTemplate restTemplate;

    @Mock
    private RepositoryRepository repositoryRepository;

    @InjectMocks
    private GitHubServiceImpl gitHubService;

    private GitHubSearchRequest searchRequest;
    private GitHubSearchResponse gitHubResponse;
    private Repository repository;

    @BeforeEach
    void setUp() {
        // Setup test data
        searchRequest = GitHubSearchRequest.builder()
                .query("spring boot")
                .language("Java")
                .sort("stars")
                .build();

        GitHubSearchResponse.GitHubRepositoryItem.Owner owner = 
                new GitHubSearchResponse.GitHubRepositoryItem.Owner("testuser");

        GitHubSearchResponse.GitHubRepositoryItem item = GitHubSearchResponse.GitHubRepositoryItem.builder()
                .id(123456L)
                .name("test-repo")
                .description("Test repository")
                .owner(owner)
                .language("Java")
                .stargazersCount(450)
                .forksCount(120)
                .updatedAt("2024-01-15T10:30:00Z")
                .build();

        gitHubResponse = GitHubSearchResponse.builder()
                .totalCount(1)
                .items(Arrays.asList(item))
                .build();

        repository = Repository.builder()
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
    }

    @Test
    @DisplayName("Should search and save repositories successfully")
    void testSearchAndSaveRepositories_Success() {
        // Given
        when(restTemplate.getForObject(anyString(), eq(GitHubSearchResponse.class)))
                .thenReturn(gitHubResponse);
        when(repositoryRepository.findByGithubId(anyLong()))
                .thenReturn(Optional.empty());
        when(repositoryRepository.save(any(Repository.class)))
                .thenReturn(repository);

        // When
        ApiResponse<List<RepositoryResponse>> response = 
                gitHubService.searchAndSaveRepositories(searchRequest);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getMessage()).isEqualTo(AppConstants.SUCCESS_REPOSITORIES_FETCHED);
        assertThat(response.getData()).hasSize(1);
        assertThat(response.getTotalCount()).isEqualTo(1L);
        
        RepositoryResponse repoResponse = response.getData().get(0);
        assertThat(repoResponse.getName()).isEqualTo("test-repo");
        assertThat(repoResponse.getLanguage()).isEqualTo("Java");
        assertThat(repoResponse.getStarsCount()).isEqualTo(450);

        // Verify interactions
        verify(restTemplate, times(1)).getForObject(anyString(), eq(GitHubSearchResponse.class));
        verify(repositoryRepository, times(1)).findByGithubId(123456L);
        verify(repositoryRepository, times(1)).save(any(Repository.class));
    }

    @Test
    @DisplayName("Should update existing repository when searching")
    void testSearchAndSaveRepositories_UpdateExisting() {
        // Given
        when(restTemplate.getForObject(anyString(), eq(GitHubSearchResponse.class)))
                .thenReturn(gitHubResponse);
        when(repositoryRepository.findByGithubId(anyLong()))
                .thenReturn(Optional.of(repository));
        when(repositoryRepository.save(any(Repository.class)))
                .thenReturn(repository);

        // When
        ApiResponse<List<RepositoryResponse>> response = 
                gitHubService.searchAndSaveRepositories(searchRequest);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getData()).hasSize(1);

        // Verify that existing repository was updated
        verify(repositoryRepository, times(1)).findByGithubId(123456L);
        verify(repositoryRepository, times(1)).save(any(Repository.class));
    }

    @Test
    @DisplayName("Should throw exception when query is null")
    void testSearchAndSaveRepositories_NullQuery() {
        // Given
        searchRequest.setQuery(null);

        // When & Then
        assertThatThrownBy(() -> gitHubService.searchAndSaveRepositories(searchRequest))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage(AppConstants.ERROR_INVALID_QUERY);

        verify(restTemplate, never()).getForObject(anyString(), eq(GitHubSearchResponse.class));
    }

    @Test
    @DisplayName("Should throw exception when query is blank")
    void testSearchAndSaveRepositories_BlankQuery() {
        // Given
        searchRequest.setQuery("   ");

        // When & Then
        assertThatThrownBy(() -> gitHubService.searchAndSaveRepositories(searchRequest))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage(AppConstants.ERROR_INVALID_QUERY);
    }

    @Test
    @DisplayName("Should throw exception when sort is invalid")
    void testSearchAndSaveRepositories_InvalidSort() {
        // Given
        searchRequest.setSort("invalid");

        // When & Then
        assertThatThrownBy(() -> gitHubService.searchAndSaveRepositories(searchRequest))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage(AppConstants.ERROR_INVALID_SORT);
    }

    @Test
    @DisplayName("Should throw GitHubApiException when API call fails")
    void testSearchAndSaveRepositories_ApiFailure() {
        // Given
        when(restTemplate.getForObject(anyString(), eq(GitHubSearchResponse.class)))
                .thenThrow(new RestClientException("API Error"));

        // When & Then
        assertThatThrownBy(() -> gitHubService.searchAndSaveRepositories(searchRequest))
                .isInstanceOf(GitHubApiException.class)
                .hasMessageContaining(AppConstants.ERROR_GITHUB_API_FAILURE);

        verify(restTemplate, times(1)).getForObject(anyString(), eq(GitHubSearchResponse.class));
    }

    @Test
    @DisplayName("Should handle empty response from GitHub API")
    void testSearchAndSaveRepositories_EmptyResponse() {
        // Given
        when(restTemplate.getForObject(anyString(), eq(GitHubSearchResponse.class)))
                .thenReturn(null);

        // When
        ApiResponse<List<RepositoryResponse>> response = 
                gitHubService.searchAndSaveRepositories(searchRequest);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getData()).isEmpty();
        assertThat(response.getTotalCount()).isEqualTo(0L);
    }

    @Test
    @DisplayName("Should retrieve stored repositories successfully")
    void testGetStoredRepositories_Success() {
        // Given
        List<Repository> repositories = Arrays.asList(repository);
        when(repositoryRepository.findByLanguageAndStarsCountGreaterThanEqual(
                anyString(), anyInt(), any(Sort.class)))
                .thenReturn(repositories);

        // When
        ApiResponse<List<RepositoryResponse>> response = 
                gitHubService.getStoredRepositories("Java", 100, "stars");

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getMessage()).isEqualTo(AppConstants.SUCCESS_REPOSITORIES_RETRIEVED);
        assertThat(response.getData()).hasSize(1);
        assertThat(response.getTotalCount()).isEqualTo(1L);

        verify(repositoryRepository, times(1))
                .findByLanguageAndStarsCountGreaterThanEqual(eq("Java"), eq(100), any(Sort.class));
    }

    @Test
    @DisplayName("Should retrieve repositories without language filter")
    void testGetStoredRepositories_NoLanguageFilter() {
        // Given
        List<Repository> repositories = Arrays.asList(repository);
        when(repositoryRepository.findByStarsCountGreaterThanEqual(anyInt(), any(Sort.class)))
                .thenReturn(repositories);

        // When
        ApiResponse<List<RepositoryResponse>> response = 
                gitHubService.getStoredRepositories(null, 50, "forks");

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getData()).hasSize(1);

        verify(repositoryRepository, times(1))
                .findByStarsCountGreaterThanEqual(eq(50), any(Sort.class));
    }

    @Test
    @DisplayName("Should use default values for null parameters")
    void testGetStoredRepositories_DefaultValues() {
        // Given
        List<Repository> repositories = Arrays.asList(repository);
        when(repositoryRepository.findByStarsCountGreaterThanEqual(anyInt(), any(Sort.class)))
                .thenReturn(repositories);

        // When
        ApiResponse<List<RepositoryResponse>> response = 
                gitHubService.getStoredRepositories(null, null, null);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getData()).hasSize(1);

        verify(repositoryRepository, times(1))
                .findByStarsCountGreaterThanEqual(eq(0), any(Sort.class));
    }

    @Test
    @DisplayName("Should handle negative minStars by converting to 0")
    void testGetStoredRepositories_NegativeMinStars() {
        // Given
        List<Repository> repositories = Arrays.asList(repository);
        when(repositoryRepository.findByStarsCountGreaterThanEqual(anyInt(), any(Sort.class)))
                .thenReturn(repositories);

        // When
        ApiResponse<List<RepositoryResponse>> response = 
                gitHubService.getStoredRepositories(null, -10, "stars");

        // Then
        assertThat(response).isNotNull();
        verify(repositoryRepository, times(1))
                .findByStarsCountGreaterThanEqual(eq(0), any(Sort.class));
    }

    @Test
    @DisplayName("Should throw exception for invalid sort field in retrieval")
    void testGetStoredRepositories_InvalidSort() {
        // When & Then
        assertThatThrownBy(() -> gitHubService.getStoredRepositories("Java", 0, "invalid"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage(AppConstants.ERROR_INVALID_SORT);
    }

    @Test
    @DisplayName("Should get repository by ID successfully")
    void testGetRepositoryById_Success() {
        // Given
        when(repositoryRepository.findById(1L)).thenReturn(Optional.of(repository));

        // When
        RepositoryResponse response = gitHubService.getRepositoryById(1L);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getName()).isEqualTo("test-repo");

        verify(repositoryRepository, times(1)).findById(1L);
    }

    @Test
    @DisplayName("Should throw exception when repository not found by ID")
    void testGetRepositoryById_NotFound() {
        // Given
        when(repositoryRepository.findById(999L)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> gitHubService.getRepositoryById(999L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining(AppConstants.ERROR_REPOSITORY_NOT_FOUND);

        verify(repositoryRepository, times(1)).findById(999L);
    }

    @Test
    @DisplayName("Should sort by forks correctly")
    void testGetStoredRepositories_SortByForks() {
        // Given
        List<Repository> repositories = Arrays.asList(repository);
        when(repositoryRepository.findByStarsCountGreaterThanEqual(anyInt(), any(Sort.class)))
                .thenReturn(repositories);

        // When
        ApiResponse<List<RepositoryResponse>> response = 
                gitHubService.getStoredRepositories(null, 0, "forks");

        // Then
        assertThat(response).isNotNull();
        verify(repositoryRepository, times(1))
                .findByStarsCountGreaterThanEqual(eq(0), any(Sort.class));
    }

    @Test
    @DisplayName("Should sort by updated correctly")
    void testGetStoredRepositories_SortByUpdated() {
        // Given
        List<Repository> repositories = Arrays.asList(repository);
        when(repositoryRepository.findByStarsCountGreaterThanEqual(anyInt(), any(Sort.class)))
                .thenReturn(repositories);

        // When
        ApiResponse<List<RepositoryResponse>> response = 
                gitHubService.getStoredRepositories(null, 0, "updated");

        // Then
        assertThat(response).isNotNull();
        verify(repositoryRepository, times(1))
                .findByStarsCountGreaterThanEqual(eq(0), any(Sort.class));
    }
}
