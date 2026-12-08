package com.qasmartpredict.backend.controller;

import io.swagger.v3.oas.annotations.tags.Tag;

import com.qasmartpredict.backend.dto.AiRecommendationDto;
import com.qasmartpredict.backend.service.AiRecommendationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "10. AI Analysis & Validation", description = "AI analysis, reviews, evidence and revision.")
@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AiRecommendationController {

    private final AiRecommendationService service;

    @GetMapping("/recommendations")
    public AiRecommendationDto getRecommendations() {

        return service.generateRecommendations();
    }
}