package com.qasmartpredict.backend.controller;

import io.swagger.v3.oas.annotations.tags.Tag;

import com.qasmartpredict.backend.dto.DefectSummaryDto;
import com.qasmartpredict.backend.service.DefectService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "05. Defects & Incidents", description = "Defect and incident quality indicators.")
@RestController
@RequestMapping("/api/defects")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class DefectController {

    private final DefectService defectService;

    @GetMapping("/summary")
    public DefectSummaryDto getSummary() {

        return defectService.calculateDefectScore();
    }
}