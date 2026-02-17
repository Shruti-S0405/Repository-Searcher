package com.github.searcher;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main Spring Boot Application class for GitHub Repository Searcher.
 * This application provides REST APIs to search GitHub repositories,
 * store them in PostgreSQL database, and retrieve stored results with filters.
 * 
 * Main application class
 * @version 1.0.0
 */
@SpringBootApplication
public class GithubSearcherApplication {

    /**
     * Main method to start the Spring Boot application.
     * 
     * @param args Command line arguments
     */
    public static void main(String[] args) {
        SpringApplication.run(GithubSearcherApplication.class, args);
    }
}
