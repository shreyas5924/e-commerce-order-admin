/*
 * Purpose: Stores the base Spring Boot REST API URL used by every Angular service.
 * Works with: core/services/*.service.ts and backend CorsConfig.java (http://localhost:8080/api).
 */

// Base address of the Spring Boot backend. Every Angular service starts its URL with this.
export const API_URL = 'http://localhost:8080/api';
