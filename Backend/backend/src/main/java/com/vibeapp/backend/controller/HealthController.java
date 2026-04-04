package com.vibeapp.backend.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Health Check Controller
 * -----------------------
 * A simple endpoint to verify the Spring Boot app is running.
 *
 * HOW IT WORKS:
 * - @RestController tells Spring: "this class handles HTTP requests
 *   and returns data directly (not an HTML page)."
 * - @GetMapping("/health") maps HTTP GET requests to /health
 *   to the health() method.
 * - The method returns a plain String, which Spring sends back
 *   as the HTTP response body with Content-Type: text/plain.
 *
 * TEST IT:
 *   Open your browser → http://localhost:8080/health
 *   You should see: "Vibe App is running"
 */
@RestController
public class HealthController {

    @GetMapping("/health")
    public String health() {
        return "Vibe App is running";
    }
}
