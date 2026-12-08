package com.qasmartpredict.backend.controller;

import io.swagger.v3.oas.annotations.Operation;

import io.swagger.v3.oas.annotations.tags.Tag;

import com.qasmartpredict.backend.dto.QisSonarResponse;
import com.qasmartpredict.backend.service.ReleaseAnalysisService;

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@Tag(name = "03. Quality Intelligence", description = "Quality indicators and release analysis.")
@RestController
@RequestMapping("/api/releases")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class ReleaseAnalysisController {

    private final ReleaseAnalysisService
            releaseAnalysisService;


    @Operation(
        summary = "Analyze release quality",
        description = "Execute the release quality analysis and return the integrated score."
    )
    @PostMapping("/{releaseId}/analyze")
    public QisSonarResponse analyzeRelease(
            @PathVariable UUID releaseId) {

        return releaseAnalysisService
                .analyzeRelease(releaseId);
    }
}