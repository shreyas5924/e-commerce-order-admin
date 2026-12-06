/*
 * Purpose: Allows the Angular frontend on http://localhost:4200 to call the Spring Boot REST API (/api/**).
 * Works with: frontend/src/app/core/api-url.ts and all REST controllers in controller/.
 */
package com.example.orderadmin.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

// @Configuration tells Spring that this class defines application setup beans/settings at startup.
@Configuration
public class CorsConfig implements WebMvcConfigurer {

    /**
     * Registers Cross-Origin Resource Sharing (CORS) rules so browsers permit Angular (port 4200)
     * to send HTTP requests to Spring Boot (port 8080).
     *
     * @param registry the Spring MVC CORS configuration registry
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOrigins("http://localhost:4200")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*");
    }
}
