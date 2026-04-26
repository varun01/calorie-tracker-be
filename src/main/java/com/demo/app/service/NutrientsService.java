package com.demo.app.service;

import com.demo.app.dto.NutrientsDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.Random;

@Service
public class NutrientsService {

    private static final Random RANDOM = new Random();

    private static final List<NutrientsDto> MOCK_DATA = List.of(
            // 1. Grilled Chicken Breast (100g)
            build(165, 31, 3.6f, 1.0f, 0.8f, 1.4f, 0, 0, 0, 74, 74, 256, 15, 0.9f),

            // 2. Avocado (100g)
            build(160, 2, 14.7f, 2.1f, 1.8f, 9.8f, 8.5f, 1.8f, 0.7f, 0, 7, 485, 12, 0.6f),

            // 3. Brown Rice cooked (100g)
            build(112, 2.6f, 0.9f, 0.2f, 0.3f, 0.3f, 23.5f, 1.8f, 0.4f, 0, 5, 79, 10, 0.5f),

            // 4. Whole Egg (large, ~50g)
            build(72, 6.3f, 5.0f, 1.6f, 0.7f, 1.9f, 0.4f, 0, 0.4f, 186, 71, 69, 28, 0.9f),

            // 5. Greek Yogurt plain (100g)
            build(59, 10, 0.4f, 0.1f, 0.0f, 0.1f, 3.6f, 0, 3.2f, 5, 36, 141, 111, 0.1f)
    );

    private final ClaudeService claudeService;

    @Autowired
    public NutrientsService(Optional<ClaudeService> claudeService) {
        this.claudeService = claudeService.orElse(null);
    }

    public boolean isLive() {
        return claudeService != null;
    }

    /**
     * Analyzes the sanitized text via Claude when the API key is available,
     * otherwise returns a randomly selected mock NutrientsDto.
     */
    public NutrientsDto analyze(String sanitizedText) {
        if (claudeService != null) {
            return claudeService.analyze(sanitizedText);
        }
        return MOCK_DATA.get(RANDOM.nextInt(MOCK_DATA.size()));
    }

    // --- builder helper to keep mock data concise ---
    private static NutrientsDto build(
            float calories, float protein, float fat,
            float saturatedFat, float polyUnsaturatedFat, float monoUnsaturatedFat,
            float carbohydrates, float fiber, float sugar,
            float cholesterol, float sodium, float potassium,
            float calcium, float iron) {

        NutrientsDto dto = new NutrientsDto();
        dto.setCalories(calories);
        dto.setProtein(protein);
        dto.setFat(fat);
        dto.setSaturatedFat(saturatedFat);
        dto.setPolyUnsaturatedFat(polyUnsaturatedFat);
        dto.setMonoUnsaturatedFat(monoUnsaturatedFat);
        dto.setCarbohydrates(carbohydrates);
        dto.setFiber(fiber);
        dto.setSugar(sugar);
        dto.setCholesterol(cholesterol);
        dto.setSodium(sodium);
        dto.setPotassium(potassium);
        dto.setCalcium(calcium);
        dto.setIron(iron);
        return dto;
    }
}
