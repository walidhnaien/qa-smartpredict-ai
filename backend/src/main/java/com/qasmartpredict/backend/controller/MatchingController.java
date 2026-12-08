package com.qasmartpredict.backend.controller;

import io.swagger.v3.oas.annotations.tags.Tag;

import com.qasmartpredict.backend.service.RequirementMatchingService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "02. Requirements & Traceability", description = "Requirements, coverage and traceability.")
@RestController
@RequestMapping("/api/matching")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class MatchingController {

    private final RequirementMatchingService matchingService;

    @PostMapping("/requirements")
    public String runRequirementMatching() {
        int linksCreated = matchingService.runMatching();

        return "Links created: " + linksCreated;
    }
}