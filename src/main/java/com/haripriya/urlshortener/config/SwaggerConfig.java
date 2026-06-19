package com.haripriya.urlshortener.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Swagger/OpenAPI Configuration using SpringDoc.
 */
@Configuration
public class SwaggerConfig {

    /**
     * Customize OpenAPI documentation for the URL Shortener endpoints.
     */
    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Production-Grade URL Shortener API")
                        .version("1.0.0")
                        .description("A high-performance, resume-impressive URL shortener microservice built with Spring Boot, JPA, H2, and Base62 encoding.")
                        .contact(new Contact()
                                .name("Haripriya")
                                .url("https://github.com/Haripriya-clou")
                                .email("haripriya@example.com"))
                        .license(new License()
                                .name("MIT License")
                                .url("https://opensource.org/licenses/MIT")));
    }
}
