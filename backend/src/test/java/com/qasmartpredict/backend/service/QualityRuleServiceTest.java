package com.qasmartpredict.backend.service;

import com.qasmartpredict.backend.domain.QualityRuleEntity;
import com.qasmartpredict.backend.dto.QualityRuleWeightRequest;
import com.qasmartpredict.backend.repository.QualityRuleRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class QualityRuleServiceTest {

    private QualityRuleRepository repository;
    private QualityRuleService service;

    private QualityRuleEntity coverage;
    private QualityRuleEntity defect;

    private final UUID coverageId = UUID.randomUUID();
    private final UUID defectId = UUID.randomUUID();

    @BeforeEach
    void setUp() {

        repository = mock(QualityRuleRepository.class);
        service = new QualityRuleService(repository);

        coverage = QualityRuleEntity.builder()
            .id(coverageId)
            .ruleName("COVERAGE")
            .weight(new BigDecimal("90"))
            .enabled(true)
            .build();

        defect = QualityRuleEntity.builder()
            .id(defectId)
            .ruleName("DEFECT")
            .weight(new BigDecimal("73"))
            .enabled(true)
            .build();

        when(repository.findAll())
            .thenReturn(List.of(coverage, defect));
    }

    private QualityRuleWeightRequest request(
            UUID id, String weight) {

        return new QualityRuleWeightRequest(
            id,
            weight == null ? null : new BigDecimal(weight)
        );
    }

    private List<QualityRuleWeightRequest> weights(
            String first, String second) {

        return List.of(
            request(coverageId, first),
            request(defectId, second)
        );
    }

    private void assertRejected(
            List<QualityRuleWeightRequest> requests) {

        ResponseStatusException exception =
            assertThrows(
                ResponseStatusException.class,
                () -> service.updateWeights(requests)
            );

        assertEquals(
            400,
            exception.getStatusCode().value()
        );

        verify(repository, never()).saveAll(anyList());

        assertEquals(
            new BigDecimal("90"),
            coverage.getWeight()
        );

        assertEquals(
            new BigDecimal("73"),
            defect.getWeight()
        );
    }

    @Test
    void BE01_validWeightsAreSaved() {

        when(repository.saveAll(anyList()))
            .thenReturn(List.of(coverage, defect));

        List<QualityRuleEntity> result =
            service.updateWeights(weights("100", "80"));

        assertEquals(2, result.size());

        assertEquals(
            new BigDecimal("100"),
            coverage.getWeight()
        );

        assertEquals(
            new BigDecimal("80"),
            defect.getWeight()
        );

        verify(repository, times(1))
            .saveAll(anyList());
    }

    @Test
    void BE02_negativeWeightIsRejected() {
        assertRejected(weights("100", "-1"));
    }

    @Test
    void BE03_weightAbove100IsRejected() {
        assertRejected(weights("100", "101"));
    }

    @Test
    void BE04_unknownIdIsRejected() {

        assertRejected(List.of(
            request(coverageId, "100"),
            request(UUID.randomUUID(), "80")
        ));
    }

    @Test
    void BE05_duplicateIdIsRejected() {

        assertRejected(List.of(
            request(coverageId, "100"),
            request(coverageId, "80")
        ));
    }

    @Test
    void BE06_nullWeightIsRejected() {
        assertRejected(weights("100", null));
    }

    @Test
    void BE07_zeroTotalIsRejected() {
        assertRejected(weights("0", "0"));
    }

    @Test
    void BE08_emptyListIsRejected() {
        assertRejected(List.of());
    }

    @Test
    void BE09_incompleteListIsRejected() {

        assertRejected(List.of(
            request(coverageId, "100")
        ));
    }

    @Test
    void BE10_excessivePrecisionIsRejected() {
        assertRejected(weights("100", "80.123"));
    }

    @Test
    void BE11_nullListIsRejected() {
        assertRejected(null);
    }

    @Test
    void BE12_nullIdIsRejected() {

        assertRejected(List.of(
            request(coverageId, "100"),
            request(null, "80")
        ));
    }

    @Test
    void BE13_nullElementIsRejected() {

        assertRejected(Arrays.asList(
            request(coverageId, "100"),
            null
        ));
    }

    @Test
    void BE14_boundaryValuesAreAccepted() {

        when(repository.saveAll(anyList()))
            .thenReturn(List.of(coverage, defect));

        service.updateWeights(weights("0", "100"));

        assertEquals(
            BigDecimal.ZERO,
            coverage.getWeight()
        );

        assertEquals(
            new BigDecimal("100"),
            defect.getWeight()
        );

        verify(repository, times(1))
            .saveAll(anyList());
    }

    @Test
    void BE15_disabledWeightDoesNotCount() {

        defect.setEnabled(false);

        assertRejected(weights("0", "100"));
    }
}
