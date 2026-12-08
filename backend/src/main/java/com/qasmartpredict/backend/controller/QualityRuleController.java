package com.qasmartpredict.backend.controller;

import io.swagger.v3.oas.annotations.Operation;

import io.swagger.v3.oas.annotations.tags.Tag;

import com.qasmartpredict.backend.domain.QualityRuleEntity;
import com.qasmartpredict.backend.repository.QualityRuleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.UUID;

import java.util.List;

@Tag(name = "04. Quality Rules Management", description = "Manage quality rules and scoring weights.")
@RestController
@RequestMapping("/api/quality-rules")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class QualityRuleController {

    private final QualityRuleRepository repository;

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
        @RequestParam Double weight
) {
    QualityRuleEntity rule = repository.findById(id)
            .orElseThrow(() -> new RuntimeException("Quality rule not found"));

    rule.setWeight(BigDecimal.valueOf(weight));

    return repository.save(rule);
}







}