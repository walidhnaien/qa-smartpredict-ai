package com.qasmartpredict.backend.controller;

import io.swagger.v3.oas.annotations.Operation;

import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.*;
import com.qasmartpredict.backend.service.orchestrator.QaOrchestratorService;
import com.qasmartpredict.backend.service.orchestrator.ResourcePreflightService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
@Tag(name = "09. AI Multi-Agent Orchestration", description = "Execute and monitor multi-agent workflows.")
@RestController
@RequestMapping("/api/ai/orchestrator")
@CrossOrigin(origins="http://localhost:4200")
public class QaOrchestratorController {
    private final QaOrchestratorService service;
    private final ResourcePreflightService preflight;
    public QaOrchestratorController(QaOrchestratorService service, ResourcePreflightService preflight) { this.service=service; this.preflight=preflight; }
    @Operation(
        summary = "Check resource availability",
        description = "Check memory, disk space and required Ollama models before execution."
    )
    @GetMapping("/preflight") public Map<String,Object> preflight() { return preflight.inspect(); }
    @Operation(
        summary = "Inspect AI runtime",
        description = "Retrieve information about the current Ollama runtime."
    )
    @GetMapping("/runtime") public Map<String,Object> runtime() { return preflight.runtime(); }
    public record RunRequest(UUID releaseId,String mode) {}
    @Operation(
        summary = "Start multi-agent quality analysis",
        description = "Submit an asynchronous workflow execution for a selected release."
    )
    @PostMapping("/run") public ResponseEntity<Map<String,Object>> start(@RequestBody RunRequest request) {
        return ResponseEntity.accepted().body(service.start(request.releaseId(),request.mode()));
    }
    @Operation(
        summary = "Retrieve workflow status",
        description = "Retrieve the current state of a workflow execution."
    )
    @GetMapping("/run/{runId}") public Map<String,Object> get(@PathVariable UUID runId) { return service.get(runId); }
    @Operation(
        summary = "Retrieve workflow steps",
        description = "Retrieve execution status and information for the eight workflow steps."
    )
    @GetMapping("/run/{runId}/steps") public List<Map<String,Object>> steps(@PathVariable UUID runId) { return service.steps(runId); }
    @Operation(
        summary = "Retrieve workflow results",
        description = "Retrieve the analysis results and associated validation information."
    )
    @GetMapping("/run/{runId}/result") public Map<String,Object> result(@PathVariable UUID runId) throws Exception { return service.result(runId); }
    @Operation(
        summary = "List workflow executions",
        description = "Retrieve the recorded workflow executions."
    )
    @GetMapping("/runs") public List<Map<String,Object>> runs() { return service.runs(); }
}
