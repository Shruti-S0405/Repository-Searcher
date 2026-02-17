package com.github.searcher.config;

import com.github.searcher.constants.AppConstants;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;

/**
 * RestTemplate Configuration.
 * This class configures RestTemplate bean for making HTTP requests to external APIs.
 * 
 * Design Pattern: 
 * - Configuration class using Spring's @Configuration and @Bean annotations
 * - Uses RestTemplateBuilder for building RestTemplate with custom configurations
 * 
 * Best Practice: Define RestTemplate as a bean for dependency injection
 * 
 * REST Template configuration
 * @version 1.0.0
 */
@Configuration
public class RestTemplateConfig {

    /**
     * Configure RestTemplate bean with custom settings.
     * Sets appropriate timeouts and default headers for GitHub API calls.
     * 
     * @param builder RestTemplateBuilder provided by Spring Boot
     * @return Configured RestTemplate instance
     */
    @Bean
    public RestTemplate restTemplate(RestTemplateBuilder builder) {
        return builder
                // Set connection timeout (5 seconds)
                .setConnectTimeout(Duration.ofSeconds(5))
                // Set read timeout (10 seconds)
                .setReadTimeout(Duration.ofSeconds(10))
                // Set default headers for GitHub API
                .defaultHeader(AppConstants.HEADER_ACCEPT, AppConstants.HEADER_VALUE_APPLICATION_JSON)
                .defaultHeader(AppConstants.HEADER_USER_AGENT, AppConstants.HEADER_VALUE_USER_AGENT)
                .build();
    }
}
