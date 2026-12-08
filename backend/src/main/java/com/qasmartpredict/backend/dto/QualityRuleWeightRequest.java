package com.qasmartpredict.backend.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record QualityRuleWeightRequest(
    UUID id,
    BigDecimal weight
) {
}
