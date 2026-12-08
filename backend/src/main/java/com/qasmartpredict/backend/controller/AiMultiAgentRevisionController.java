package com.qasmartpredict.backend.controller;

import io.swagger.v3.oas.annotations.tags.Tag;

import com.qasmartpredict.backend.service.AiMultiAgentRevisionService;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@Tag(name = "10. AI Analysis & Validation", description = "AI analysis, reviews, evidence and revision.")
@RestController
@RequestMapping("/api/ai/multi-agent/revision")
public class AiMultiAgentRevisionController {
    private final AiMultiAgentRevisionService service;
    public AiMultiAgentRevisionController(AiMultiAgentRevisionService service) {
        this.service = service;
    }
    @PostMapping("/{validationId}")
    public Map<String,Object> revise(@PathVariable UUID validationId) throws Exception {
        return service.revise(validationId);
    }
    @GetMapping("/{validationId}")
    public List<Map<String,Object>> history(@PathVariable UUID validationId) {
        return service.history(validationId);
    }
}
