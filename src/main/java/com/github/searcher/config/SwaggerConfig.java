package com.github.searcher.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.github.searcher.constants.AppConstants;

import java.util.List;

/**
 * Swagger/OpenAPI Configuration.
 * This class configures Swagger UI for API documentation.
 * 
 * Design Pattern: Configuration class using Spring's @Configuration and @Bean annotations.
 * Access Swagger UI at: http://localhost:8080/swagger-ui.html
 * 
 * Swagger/OpenAPI configuration
 * @version 1.0.0
 */
@Configuration
public class SwaggerConfig {

    /**
     * Configure OpenAPI documentation bean.
     * This method creates comprehensive API documentation accessible via Swagger UI.
     * 
     * @return OpenAPI configuration
     */
    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title(AppConstants.SWAGGER_TITLE)
                        .description(AppConstants.SWAGGER_DESCRIPTION)
                        .version(AppConstants.SWAGGER_VERSION)
                        .contact(new Contact()
                                .name(AppConstants.SWAGGER_CONTACT_NAME)
                                .email(AppConstants.SWAGGER_CONTACT_EMAIL)))
                .servers(List.of(
                        new Server()
                                .url("http://localhost:8080")
                                .description("Local Development Server")
                ));
    }
}
