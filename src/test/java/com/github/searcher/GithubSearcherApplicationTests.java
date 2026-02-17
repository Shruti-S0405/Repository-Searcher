package com.github.searcher;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

/**
 * Integration test for Spring Boot Application context.
 * This test ensures that the application context loads successfully.
 * 
 * Test class for GithubSearcherApplication
 * @version 1.0.0
 */
@SpringBootTest
@TestPropertySource(locations = "classpath:application.properties")
class GithubSearcherApplicationTests {

    /**
     * Test that the application context loads successfully.
     * This is a smoke test to ensure all Spring beans are properly configured.
     */
    @Test
    void contextLoads() {
        // If this test passes, it means the application context loaded successfully
    }
}
