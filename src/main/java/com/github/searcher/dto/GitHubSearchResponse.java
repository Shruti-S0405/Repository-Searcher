package com.github.searcher.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Data Transfer Object for GitHub API Search Response.
 * This class maps the response from GitHub's search API.
 * 
 * Design Pattern: DTO pattern to map external API response.
 * 
 * DTO for GitHub search response
 * @version 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Response from GitHub search API")
public class GitHubSearchResponse {

    /**
     * Total count of repositories found
     */
    @JsonProperty("total_count")
    @Schema(description = "Total number of repositories found")
    private Integer totalCount;

    /**
     * List of repository items
     */
    @JsonProperty("items")
    @Schema(description = "List of repositories")
    private List<GitHubRepositoryItem> items;

    /**
     * Inner class representing a repository item from GitHub API
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class GitHubRepositoryItem {

        @JsonProperty("id")
        private Long id;

        @JsonProperty("name")
        private String name;

        @JsonProperty("description")
        private String description;

        @JsonProperty("owner")
        private Owner owner;

        @JsonProperty("language")
        private String language;

        @JsonProperty("stargazers_count")
        private Integer stargazersCount;

        @JsonProperty("forks_count")
        private Integer forksCount;

        @JsonProperty("updated_at")
        private String updatedAt;

        /**
         * Inner class representing repository owner
         */
        @Data
        @NoArgsConstructor
        @AllArgsConstructor
        public static class Owner {
            @JsonProperty("login")
            private String login;
        }
    }
}
