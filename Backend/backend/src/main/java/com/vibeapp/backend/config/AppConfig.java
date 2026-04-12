package com.vibeapp.backend.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

/**
 * General application beans.
 *
 * RestTemplate is Spring's synchronous HTTP client for making
 * REST calls to external APIs (like Spotify). We register it
 * as a bean so any @Service can inject it directly.
 */
@Configuration
public class AppConfig {

    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
}
