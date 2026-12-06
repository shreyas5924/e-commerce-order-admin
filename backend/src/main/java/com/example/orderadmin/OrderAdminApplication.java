/*
 * Purpose: Entry point that starts the Spring Boot backend application.
 * Works with: application.properties (configuration), config/CorsConfig.java, and all controllers/services/repositories under com.example.orderadmin.
 */
package com.example.orderadmin;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// @SpringBootApplication enables auto-configuration, component scanning in this package, and Spring Boot startup.
@SpringBootApplication
public class OrderAdminApplication {

    /**
     * Starts the embedded Tomcat web server and loads the Spring application context.
     *
     * @param args command-line arguments passed when running the application
     */
    public static void main(String[] args) {
        SpringApplication.run(OrderAdminApplication.class, args);
    }
}
