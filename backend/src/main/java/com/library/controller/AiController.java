package com.library.controller;

import com.library.dto.AiRecommendationRequest;
import com.library.dto.AiRecommendationResponse;
import com.library.dto.ApiResponse;
import com.library.dto.ChatRequestDto;
import com.library.dto.ChatResponseDto;
import com.library.service.AiIntegrationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/ai")
@CrossOrigin(origins = "*")
public class AiController {

    private final AiIntegrationService aiIntegrationService;

    public AiController(AiIntegrationService aiIntegrationService) {
        this.aiIntegrationService = aiIntegrationService;
    }

    @PostMapping("/recommend")
    public ResponseEntity<ApiResponse<AiRecommendationResponse>> getRecommendations(@RequestBody AiRecommendationRequest request) {
        AiRecommendationResponse res = aiIntegrationService.getRecommendations(request);
        return ResponseEntity.ok(ApiResponse.ok("Recommendations generated", res));
    }

    @PostMapping("/chat")
    public ResponseEntity<ApiResponse<ChatResponseDto>> chatWithAssistant(@RequestBody ChatRequestDto request) {
        ChatResponseDto res = aiIntegrationService.getChatResponse(request);
        return ResponseEntity.ok(ApiResponse.ok("Chat response generated", res));
    }
}
