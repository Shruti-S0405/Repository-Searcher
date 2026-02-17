package com.github.searcher.repository;

import com.github.searcher.entity.Repository;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/**
 * JPA Repository interface for Repository entity.
 * This interface provides database operations for GitHub repositories.
 * 
 * Design Pattern:
 * - Repository pattern for data access abstraction
 * - Spring Data JPA provides implementation at runtime
 * 
 * Best Practice:
 * - Interface-based programming for loose coupling
 * - Method naming convention for query derivation
 * - Custom queries using @Query annotation
 * 
 * JPA Repository for Repository entity
 * @version 1.0.0
 */
@org.springframework.stereotype.Repository
public interface RepositoryRepository extends JpaRepository<Repository, Long> {

    /**
     * Find repository by GitHub ID.
     * Used to check if repository already exists in database.
     * 
     * @param githubId GitHub repository ID
     * @return Optional containing repository if found
     */
    Optional<Repository> findByGithubId(Long githubId);

    /**
     * Find repositories by programming language.
     * 
     * @param language Programming language
     * @param sort Sort criteria
     * @return List of repositories
     */
    List<Repository> findByLanguage(String language, Sort sort);

    /**
     * Find repositories by minimum stars count.
     * 
     * @param minStars Minimum stars count
     * @param sort Sort criteria
     * @return List of repositories
     */
    List<Repository> findByStarsCountGreaterThanEqual(Integer minStars, Sort sort);

    /**
     * Find repositories by language and minimum stars count.
     * 
     * @param language Programming language
     * @param minStars Minimum stars count
     * @param sort Sort criteria
     * @return List of repositories
     */
    List<Repository> findByLanguageAndStarsCountGreaterThanEqual(
            String language, 
            Integer minStars, 
            Sort sort
    );

    /**
     * Custom query to find all repositories with optional filters.
     * This method provides flexibility for complex filtering.
     * 
     * @param language Programming language (optional)
     * @param minStars Minimum stars count
     * @param sort Sort criteria
     * @return List of repositories
     */
    @Query("SELECT r FROM Repository r WHERE " +
           "(:language IS NULL OR r.language = :language) AND " +
           "(r.starsCount >= :minStars)")
    List<Repository> findRepositoriesWithFilters(
            @Param("language") String language,
            @Param("minStars") Integer minStars,
            Sort sort
    );

    /**
     * Check if repository exists by GitHub ID.
     * 
     * @param githubId GitHub repository ID
     * @return true if exists, false otherwise
     */
    boolean existsByGithubId(Long githubId);
}
