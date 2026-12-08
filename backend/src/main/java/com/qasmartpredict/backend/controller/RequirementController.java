package com.qasmartpredict.backend.controller;

import io.swagger.v3.oas.annotations.tags.Tag;

import com.qasmartpredict.backend.domain.RequirementEntity;
import com.qasmartpredict.backend.service.RequirementService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "02. Requirements & Traceability", description = "Requirements, coverage and traceability.")
@RestController
@RequestMapping("/api/requirements")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class RequirementController {

    private final RequirementService requirementService;

    @GetMapping
    public List<RequirementEntity> getAllRequirements() {
        return requirementService.findAll();
    }
}