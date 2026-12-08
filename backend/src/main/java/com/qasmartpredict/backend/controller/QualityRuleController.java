package com.qasmartpredict.backend.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import com.qasmartpredict.backend.domain.QualityRuleEntity;
import com.qasmartpredict.backend.dto.QualityRuleWeightRequest;
import com.qasmartpredict.backend.repository.QualityRuleRepository;
import com.qasmartpredict.backend.service.QualityRuleService;

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Tag(
    name = "04. Quality Rules Management",
    description = "Manage quality rules and scoring weights."
)
@RestController
@RequestMapping("/api/quality-rules")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class QualityRuleController {

    private final QualityRuleRepository repository;
    private final QualityRuleService qualityRuleService;

    @Operation(
        summary = "Retrieve quality rules",
        description = "List the quality scoring rules and their configured weights."
    )
    @GetMapping
    public List<QualityRuleEntity> getRules() {
        return repository.findAll();
    }

    @Operation(
        summary = "Update quality rule weight",
        description = "Modify the configured weight of a quality rule."
    )
    @PutMapping("/{id}/weight")
    public QualityRuleEntity updateWeight(
            @PathVariable UUID id,
            @RequestParam Double weight) {

        QualityRuleEntity rule = repository.findById(id)
            .orElseThrow(() ->
                new RuntimeException("Quality rule not found"));

        rule.setWeight(BigDecimal.valueOf(weight));

        return repository.save(rule);
    }

    @Operation(
        summary = "Update all quality rule weights",
        description = "Validate and persist the complete set of quality rule weights in one transaction."
    )
    @PutMapping("/weights")
    public List<QualityRuleEntity> updateWeights(
            @RequestBody List<QualityRuleWeightRequest> requests) {

        return qualityRuleService.updateWeights(requests);
    }
}
