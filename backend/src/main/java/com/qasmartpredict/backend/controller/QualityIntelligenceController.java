package com.qasmartpredict.backend.controller;

import io.swagger.v3.oas.annotations.Operation;

import io.swagger.v3.oas.annotations.tags.Tag;

import com.qasmartpredict.backend.dto.QualityIntelligenceDto;
import com.qasmartpredict.backend.service.QualityIntelligenceService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@Tag(name = "03. Quality Intelligence", description = "Quality indicators and release analysis.")
@RestController
@RequestMapping("/api/quality-intelligence")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class QualityIntelligenceController {

    private final QualityIntelligenceService service;

    /*
     * ==========================================================
     * QIS GLOBAL / HISTORIQUE
     * ==========================================================
     */
    @Operation(
        summary = "Calculate quality indicators",
        description = "Calculate the global business quality indicators."
    )
    @GetMapping
    public QualityIntelligenceDto getScore() {

        return service.calculate();
    }


    /*
     * ==========================================================
     * QIS METIER PAR RELEASE
     * ==========================================================
     */
    @Operation(
        summary = "Calculate release quality indicators",
        description = "Calculate business quality indicators for a selected release."
    )
    @GetMapping("/release/{releaseId}")
    public QualityIntelligenceDto getScoreByRelease(
            @PathVariable UUID releaseId) {

        return service.calculate(releaseId);
    }
}