/*
 * Purpose: Smoke test verifying that the Spring Boot application context starts without errors.
 * Works with: OrderAdminApplication.java and application.properties (connects to MySQL using DB_PASSWORD).
 */
package com.example.orderadmin;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

// @SpringBootTest boots the full Spring context during ./mvnw clean verify to catch wiring or configuration errors.
@SpringBootTest
class OrderAdminApplicationTests {

    /**
     * Confirms that all beans, JPA repositories, and database settings load cleanly.
     */
    @Test
    void contextLoads() {
    }
}
