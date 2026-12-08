package com.qasmartpredict.backend.service;

import com.qasmartpredict.backend.domain.QualityRuleEntity;
import com.qasmartpredict.backend.dto.QualityRuleWeightRequest;
import com.qasmartpredict.backend.repository.QualityRuleRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class QualityRuleService {

    private final QualityRuleRepository repository;

    private static final BigDecimal MAX_WEIGHT =
        BigDecimal.valueOf(100);

    @Transactional
    public List<QualityRuleEntity> updateWeights(
            List<QualityRuleWeightRequest> requests) {

        if (requests == null || requests.isEmpty()) {
            throw badRequest("Quality rules are required");
        }

        List<QualityRuleEntity> rules = repository.findAll();

        Map<UUID, QualityRuleEntity> existing = new HashMap<>();

        for (QualityRuleEntity rule : rules) {
            existing.put(rule.getId(), rule);
        }

        Map<UUID, BigDecimal> updates = new HashMap<>();

        // 1. Validate every requested coefficient
        for (QualityRuleWeightRequest request : requests) {

            if (request == null ||
                request.id() == null ||
                request.weight() == null) {

                throw badRequest("Rule ID and weight are required");
            }

            UUID id = request.id();
            BigDecimal weight = request.weight();

            if (!existing.containsKey(id)) {
                throw badRequest("Unknown quality rule: " + id);
            }

            if (updates.containsKey(id)) {
                throw badRequest("Duplicate quality rule: " + id);
            }

            if (weight.compareTo(BigDecimal.ZERO) < 0 ||
                weight.compareTo(MAX_WEIGHT) > 0) {

                throw badRequest("Weight must be between 0 and 100");
            }

            if (weight.stripTrailingZeros().scale() > 2) {
                throw badRequest("Weight supports at most two decimal places");
            }

            updates.put(id, weight);
        }

        // 2. Require a complete set of coefficients
        if (!updates.keySet().equals(existing.keySet())) {
            throw badRequest("All quality rules must be provided");
        }

        // 3. Validate the final enabled weight total
        BigDecimal total = BigDecimal.ZERO;

        for (QualityRuleEntity rule : rules) {

            if (Boolean.TRUE.equals(rule.getEnabled())) {
                total = total.add(updates.get(rule.getId()));
            }
        }

        if (total.compareTo(BigDecimal.ZERO) <= 0) {
            throw badRequest(
                "Total enabled weight must be greater than zero"
            );
        }

        // 4. Apply changes only after successful validation
        for (QualityRuleEntity rule : rules) {
            rule.setWeight(updates.get(rule.getId()));
        }

        // 5. Persist all coefficients in one transaction
        return repository.saveAll(rules);
    }

    private ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(
            HttpStatus.BAD_REQUEST,
            message
        );
    }
}
