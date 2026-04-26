package com.demo.app.config;

import com.demo.app.service.ClaudeService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ClaudeConfig {

    /**
     * Creates ClaudeService only when ANTHROPIC_API_KEY is present.
     * Returns null (bean absent) when the key is missing — allowing the app to
     * start and fall back to mock data in NutrientsService.
     */
    @Bean
    public ClaudeService claudeService(
            @Value("${claude.api.url}") String apiUrl,
            ObjectMapper objectMapper) {

        String apiKey = System.getenv("ANTHROPIC_API_KEY");
        if (apiKey == null || apiKey.isBlank()) {
            return null;
        }

        try {
            return new ClaudeService(apiUrl, objectMapper);
        } catch (Exception e) {
            return null;
        }
    }
}
