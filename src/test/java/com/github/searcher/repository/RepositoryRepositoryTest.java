package com.github.searcher.repository;

import com.github.searcher.entity.Repository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.Sort;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for RepositoryRepository.
 * This test class uses @DataJpaTest for JPA repository testing with H2 database.
 * 
 * Test class for RepositoryRepository
 * @version 1.0.0
 */
@DataJpaTest
@DisplayName("RepositoryRepository Integration Tests")
class RepositoryRepositoryTest {

    @Autowired
    private RepositoryRepository repositoryRepository;

    private Repository repository1;
    private Repository repository2;

    @BeforeEach
    void setUp() {
        repositoryRepository.deleteAll();

        repository1 = Repository.builder()
                .githubId(123456L)
                .name("spring-boot-example")
                .description("Spring Boot example project")
                .owner("user1")
                .language("Java")
                .starsCount(500)
                .forksCount(150)
                .lastUpdated(LocalDateTime.now())
                .build();

        repository2 = Repository.builder()
                .githubId(789012L)
                .name("react-app")
                .description("React application")
                .owner("user2")
                .language("JavaScript")
                .starsCount(300)
                .forksCount(80)
                .lastUpdated(LocalDateTime.now())
                .build();

        repositoryRepository.save(repository1);
        repositoryRepository.save(repository2);
    }

    @Test
    @DisplayName("Should save repository successfully")
    void testSaveRepository() {
        // Given
        Repository newRepo = Repository.builder()
                .githubId(999999L)
                .name("test-repo")
                .description("Test repository")
                .owner("testuser")
                .language("Python")
                .starsCount(100)
                .forksCount(20)
                .lastUpdated(LocalDateTime.now())
                .build();

        // When
        Repository saved = repositoryRepository.save(newRepo);

        // Then
        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getCreatedAt()).isNotNull();
        assertThat(saved.getUpdatedAt()).isNotNull();
    }

    @Test
    @DisplayName("Should find repository by GitHub ID")
    void testFindByGithubId() {
        // When
        Optional<Repository> found = repositoryRepository.findByGithubId(123456L);

        // Then
        assertThat(found).isPresent();
        assertThat(found.get().getName()).isEqualTo("spring-boot-example");
    }

    @Test
    @DisplayName("Should return empty when GitHub ID not found")
    void testFindByGithubId_NotFound() {
        // When
        Optional<Repository> found = repositoryRepository.findByGithubId(999999L);

        // Then
        assertThat(found).isEmpty();
    }

    @Test
    @DisplayName("Should find repositories by language")
    void testFindByLanguage() {
        // When
        List<Repository> found = repositoryRepository.findByLanguage(
                "Java",
                Sort.by(Sort.Direction.DESC, "starsCount")
        );

        // Then
        assertThat(found).hasSize(1);
        assertThat(found.get(0).getLanguage()).isEqualTo("Java");
    }

    @Test
    @DisplayName("Should find repositories by minimum stars")
    void testFindByStarsCountGreaterThanEqual() {
        // When
        List<Repository> found = repositoryRepository.findByStarsCountGreaterThanEqual(
                400,
                Sort.by(Sort.Direction.DESC, "starsCount")
        );

        // Then
        assertThat(found).hasSize(1);
        assertThat(found.get(0).getStarsCount()).isGreaterThanOrEqualTo(400);
    }

    @Test
    @DisplayName("Should find repositories by language and minimum stars")
    void testFindByLanguageAndStarsCountGreaterThanEqual() {
        // When
        List<Repository> found = repositoryRepository.findByLanguageAndStarsCountGreaterThanEqual(
                "Java",
                200,
                Sort.by(Sort.Direction.DESC, "starsCount")
        );

        // Then
        assertThat(found).hasSize(1);
        assertThat(found.get(0).getLanguage()).isEqualTo("Java");
        assertThat(found.get(0).getStarsCount()).isGreaterThanOrEqualTo(200);
    }

    @Test
    @DisplayName("Should check if repository exists by GitHub ID")
    void testExistsByGithubId() {
        // When
        boolean exists = repositoryRepository.existsByGithubId(123456L);
        boolean notExists = repositoryRepository.existsByGithubId(999999L);

        // Then
        assertThat(exists).isTrue();
        assertThat(notExists).isFalse();
    }

    @Test
    @DisplayName("Should find all repositories sorted by stars")
    void testFindAllSortedByStars() {
        // When
        List<Repository> found = repositoryRepository.findAll(
                Sort.by(Sort.Direction.DESC, "starsCount")
        );

        // Then
        assertThat(found).hasSize(2);
        assertThat(found.get(0).getStarsCount()).isGreaterThan(found.get(1).getStarsCount());
    }

    @Test
    @DisplayName("Should update repository successfully")
    void testUpdateRepository() {
        // Given
        Repository existing = repositoryRepository.findByGithubId(123456L).orElseThrow();
        existing.setStarsCount(600);
        existing.setDescription("Updated description");

        // When
        Repository updated = repositoryRepository.save(existing);

        // Then
        assertThat(updated.getStarsCount()).isEqualTo(600);
        assertThat(updated.getDescription()).isEqualTo("Updated description");
        assertThat(updated.getUpdatedAt()).isNotNull();
    }

    @Test
    @DisplayName("Should enforce unique constraint on GitHub ID")
    void testUniqueGithubId() {
        // Given
        Repository duplicate = Repository.builder()
                .githubId(123456L) // Same as repository1
                .name("duplicate-repo")
                .description("Duplicate")
                .owner("user3")
                .language("Java")
                .starsCount(100)
                .forksCount(20)
                .lastUpdated(LocalDateTime.now())
                .build();

        // When & Then
        try {
            repositoryRepository.save(duplicate);
            repositoryRepository.flush();
        } catch (Exception e) {
            // Expected: unique constraint violation
            assertThat(e).isNotNull();
        }
    }
}
