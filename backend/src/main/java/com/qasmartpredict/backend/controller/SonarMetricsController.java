package com.qasmartpredict.backend.controller;

import io.swagger.v3.oas.annotations.Operation;

import io.swagger.v3.oas.annotations.tags.Tag;

import com.qasmartpredict.backend.dto.QisSonarResponse;
import com.qasmartpredict.backend.dto.SonarMetric;
import com.qasmartpredict.backend.repository.SonarMetricRepository;
import com.qasmartpredict.backend.service.QisSonarIntegrationService;
import com.qasmartpredict.backend.service.SonarImportService;
import com.qasmartpredict.backend.service.SonarScoreService;

import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.UUID;
import java.util.List;

@Tag(name = "07. SonarQube Metrics", description = "Static code analysis and integrated QIS.")
@RestController
@RequestMapping("/api/sonar")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class SonarMetricsController {

    private final SonarMetricRepository repository;

    private final SonarImportService sonarImportService;

    private final SonarScoreService sonarScoreService;

    private final QisSonarIntegrationService qisSonarIntegrationService;


    /*
     * ==========================================================
     * ENREGISTRER MANUELLEMENT UNE ANALYSE SONAR
     * ==========================================================
     *
     * POST /api/sonar
     *
     * Le score Sonar est calculé automatiquement avant
     * l'enregistrement en base.
     */

    @Operation(
        summary = "Save SonarQube metrics",
        description = "Store code quality metrics and calculate the associated Sonar score."
    )
    @PostMapping
    public ResponseEntity<SonarMetric> save(
            @RequestBody SonarMetric sonarMetric) {

        double score =
                sonarScoreService.calculateScore(
                        sonarMetric
                );

        sonarMetric.setSonarScore(score);

        SonarMetric saved =
                repository.save(sonarMetric);

        return ResponseEntity.ok(saved);
    }


    /*
     * ==========================================================
     * RECUPERER TOUTES LES ANALYSES SONAR
     * ==========================================================
     *
     * GET /api/sonar
     */

    @Operation(
        summary = "List SonarQube metrics",
        description = "Retrieve stored static code analysis metrics."
    )
    @GetMapping
    public List<SonarMetric> findAll() {

        return repository.findAll();
    }


    /*
     * ==========================================================
     * RECUPERER UNE ANALYSE SONAR PAR ID
     * ==========================================================
     *
     * GET /api/sonar/{id}
     */

    @Operation(
        summary = "Retrieve SonarQube metrics by ID",
        description = "Retrieve a specific stored SonarQube analysis."
    )
    @GetMapping("/{id}")
    public ResponseEntity<SonarMetric> findById(
            @PathVariable Long id) {

        return repository
                .findById(id)
                .map(ResponseEntity::ok)
                .orElse(
                        ResponseEntity
                                .notFound()
                                .build()
                );
    }


    /*
     * ==========================================================
     * DERNIERE ANALYSE SONAR D'UN PROJET
     * ==========================================================
     *
     * GET /api/sonar/project/{projectId}/latest
     */

    @Operation(
        summary = "Retrieve latest project metrics",
        description = "Retrieve the most recent SonarQube metrics for a project."
    )
    @GetMapping("/project/{projectId}/latest")
    public ResponseEntity<SonarMetric> latestForProject(
            @PathVariable Long projectId) {

        return repository
                .findTopByProjectIdOrderByAnalysisDateDesc(
                        projectId
                )
                .map(ResponseEntity::ok)
                .orElse(
                        ResponseEntity
                                .notFound()
                                .build()
                );
    }


    /*
     * ==========================================================
     * IMPORT DU FICHIER SONAR STATIQUE
     * ==========================================================
     *
     * POST /api/sonar/import-static
     *
     * Paramètres :
     * projectId
     * releaseId
     */

    @Operation(
        summary = "Import static SonarQube metrics",
        description = "Import static code quality data for a project and release."
    )
    @PostMapping("/import-static")
public ResponseEntity<SonarMetric> importStatic(
        @RequestParam Long projectId,
        @RequestParam UUID releaseId) {

    try {

        SonarMetric sonarMetric =
                sonarImportService
                        .importStaticSonarResult(
                                projectId,
                                releaseId
                        );

        return ResponseEntity.ok(sonarMetric);

    } catch (Exception e) {

        e.printStackTrace();

        return ResponseEntity
                .internalServerError()
                .build();
    }
}



@Operation(
    summary = "Retrieve latest release metrics",
    description = "Retrieve the most recent SonarQube metrics associated with a release."
)
@GetMapping("/release/{releaseId}/latest")
public ResponseEntity<SonarMetric> latestForRelease(
        @PathVariable UUID releaseId) {

    return repository
            .findTopByReleaseIdOrderByAnalysisDateDesc(releaseId)
            .map(ResponseEntity::ok)
            .orElse(
                    ResponseEntity
                            .notFound()
                            .build()
            );
}

    /*
     * ==========================================================
     * QIS FINAL AVEC SONAR
     * ==========================================================
     *
     * GET /api/sonar/qis/{projectId}
     *
     * IMPORTANT :
     *
     * Le frontend ne fournit plus currentQis.
     *
     * Le backend :
     *
     * 1. calcule Coverage
     * 2. calcule Defect
     * 3. calcule Feedback
     * 4. calcule Incident
     * 5. calcule RCA
     * 6. calcule le QIS métier
     * 7. récupère le dernier Sonar Score
     * 8. calcule le QIS final
     *
     * QIS FINAL =
     *
     * QIS métier × 80 %
     * +
     * Sonar Score × 20 %
     */

    @Operation(
        summary = "Calculate integrated project QIS",
        description = "Calculate the integrated quality score including SonarQube metrics."
    )
    @GetMapping("/qis/{projectId}")
    public ResponseEntity<QisSonarResponse> calculateQisWithSonar(
            @PathVariable Long projectId) {

        QisSonarResponse result =
                qisSonarIntegrationService
                        .calculateFinalQis(
                                projectId
                        );

        return ResponseEntity.ok(
                result
        );
    }
	
	
	@Operation(
	    summary = "Calculate integrated release QIS",
	    description = "Combine business quality indicators and SonarQube metrics for a release."
	)
	@GetMapping("/qis/release/{releaseId}")
public ResponseEntity<QisSonarResponse> calculateQisForRelease(
        @PathVariable UUID releaseId,
        @RequestParam(defaultValue = "1") Long projectId) {

    QisSonarResponse result =
            qisSonarIntegrationService
                    .calculateFinalQisByRelease(
                            projectId,
                            releaseId
                    );

    return ResponseEntity.ok(result);
}
	
	
	
	
	
	
	
	
}