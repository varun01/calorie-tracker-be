package com.demo.app.service;

import com.demo.app.dto.NutrientsDto;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@Service
public class ClaudeService {

    private static final String SYSTEM_PROMPT = """
            You are a nutrition expert. When given a food description, respond ONLY with a valid JSON object \
            containing nutritional information. Do not include any explanation or markdown — just raw JSON.
            The JSON must match exactly this structure:
            {
              "calories": <float>,
              "protein": <float>,
              "fat": <float>,
              "saturatedFat": <float>,
              "polyUnsaturatedFat": <float>,
              "monoUnsaturatedFat": <float>,
              "carbohydrates": <float>,
              "fiber": <float>,
              "sugar": <float>,
              "cholesterol": <float>,
              "sodium": <float>,
              "potassium": <float>,
              "calcium": <float>,
              "iron": <float>
            }
            All values should be in standard units (calories in kcal, everything else in grams or mg as appropriate).
            """;

    private final RestClient restClient;
    private final ObjectMapper objectMapper;

    @Value("${claude.api.model}")
    private String model;

    @Value("${claude.api.max-tokens}")
    private int maxTokens;

    public ClaudeService(@Value("${claude.api.url}") String apiUrl, ObjectMapper objectMapper) {
        String apiKey = System.getenv("ANTHROPIC_API_KEY");
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException("ANTHROPIC_API_KEY environment variable is not set");
        }

        this.restClient = RestClient.builder()
                .baseUrl(apiUrl)
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .defaultHeader("x-api-key", apiKey)
                .defaultHeader("anthropic-version", "2023-06-01")
                .build();

        this.objectMapper = objectMapper;
    }

    public NutrientsDto analyze(String sanitizedText) {
        Map<String, Object> requestBody = Map.of(
                "model", model,
                "max_tokens", maxTokens,
                "system", SYSTEM_PROMPT,
                "messages", List.of(
                        Map.of("role", "user", "content", sanitizedText)
                )
        );

        String responseBody = restClient.post()
                .body(requestBody)
                .retrieve()
                .body(String.class);

        return parseNutrients(responseBody);
    }

    private NutrientsDto parseNutrients(String responseBody) {
        try {
            JsonNode root = objectMapper.readTree(responseBody);
            String text = root.path("content").get(0).path("text").asText();

            // Strip any accidental markdown code fences
            text = text.replaceAll("(?s)```json\\s*", "").replaceAll("(?s)```\\s*", "").trim();

            return objectMapper.readValue(text, NutrientsDto.class);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to parse Claude response into NutrientsDto", e);
        }
    }
}
