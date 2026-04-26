package com.demo.app.controller;

import com.demo.app.dto.ApiResponse;
import com.demo.app.dto.ImagePayload;
import com.demo.app.dto.NutrientsDto;
import com.demo.app.service.NutrientsService;
import com.demo.app.service.RequestLogService;
import com.demo.app.util.TextSanitizer;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api")
public class DemoController {

    private static final List<String> ALLOWED_IMAGE_TYPES = List.of(
            "image/jpeg", "image/png", "image/gif", "image/webp", "image/bmp"
    );

    private final NutrientsService nutrientsService;
    private final RequestLogService requestLogService;

    public DemoController(NutrientsService nutrientsService, RequestLogService requestLogService) {
        this.nutrientsService = nutrientsService;
        this.requestLogService = requestLogService;
    }

    /**
     * Endpoint 1: Accepts plain text, sanitizes it, sends to Claude, returns NutrientsDto as JSON.
     * POST /api/text
     * Content-Type: text/plain
     */
    @PostMapping(value = "/text", consumes = MediaType.TEXT_PLAIN_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ApiResponse<NutrientsDto>> handleText(@RequestBody String text) {
        long start = System.currentTimeMillis();

        if (text == null || text.isBlank()) {
            requestLogService.log("/api/text", text, 400, System.currentTimeMillis() - start);
            return ResponseEntity.badRequest()
                    .body(new ApiResponse<>(false, "Request body must not be empty", null));
        }

        String sanitized = TextSanitizer.sanitize(text);

        try {
            NutrientsDto nutrients = nutrientsService.analyze(sanitized);
            long elapsed = System.currentTimeMillis() - start;
            requestLogService.log("/api/text", sanitized, 200, elapsed);
            String message = nutrientsService.isLive()
                    ? "Nutrients analyzed successfully"
                    : "Nutrients analyzed successfully (mock data)";
            return ResponseEntity.ok(new ApiResponse<>(true, message, nutrients));
        } catch (Exception e) {
            long elapsed = System.currentTimeMillis() - start;
            requestLogService.log("/api/text", sanitized, 500, elapsed);
            return ResponseEntity.internalServerError()
                    .body(new ApiResponse<>(false, "Failed to analyze nutrients: " + e.getMessage(), null));
        }
    }

    /**
     * Endpoint 2: Accepts an image upload and returns metadata as JSON.
     * POST /api/image
     * Content-Type: multipart/form-data
     * Form field: "image"
     */
    @PostMapping(value = "/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ApiResponse<ImagePayload>> handleImage(@RequestParam("image") MultipartFile file) {
        long start = System.currentTimeMillis();

        if (file == null || file.isEmpty()) {
            requestLogService.log("/api/image", null, 400, System.currentTimeMillis() - start);
            return ResponseEntity.badRequest()
                    .body(new ApiResponse<>(false, "Image file must not be empty", null));
        }

        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_IMAGE_TYPES.contains(contentType)) {
            requestLogService.log("/api/image", file.getOriginalFilename(), 400, System.currentTimeMillis() - start);
            return ResponseEntity.badRequest()
                    .body(new ApiResponse<>(false,
                            "Unsupported file type. Allowed: " + ALLOWED_IMAGE_TYPES, null));
        }

        ImagePayload payload = new ImagePayload(file.getOriginalFilename(), contentType, file.getSize());
        long elapsed = System.currentTimeMillis() - start;
        requestLogService.log("/api/image", file.getOriginalFilename(), 200, elapsed);
        return ResponseEntity.ok(new ApiResponse<>(true, "Image received successfully", payload));
    }
}
