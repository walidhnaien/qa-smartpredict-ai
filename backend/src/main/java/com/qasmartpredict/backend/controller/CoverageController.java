package com.qasmartpredict.backend.controller;

import io.swagger.v3.oas.annotations.tags.Tag;

import com.qasmartpredict.backend.dto.CoverageDto;
import com.qasmartpredict.backend.service.CoverageService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import com.qasmartpredict.backend.dto.CoverageSummaryDto;

import java.util.List;

@Tag(name = "02. Requirements & Traceability", description = "Requirements, coverage and traceability.")
@RestController
@RequestMapping("/api/coverage")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class CoverageController {

    private final CoverageService coverageService;

    @GetMapping
    public List<CoverageDto> getCoverage() {

        return coverageService.calculateCoverage();
    }
	
	
	@GetMapping("/summary")
    public CoverageSummaryDto getCoverageSummary() {

    return coverageService
            .calculateCoverageSummary();
}
	
}