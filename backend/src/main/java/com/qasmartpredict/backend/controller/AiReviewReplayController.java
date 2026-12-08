
package com.qasmartpredict.backend.controller;

import io.swagger.v3.oas.annotations.tags.Tag;

import com.qasmartpredict.backend.service.AiReviewReplayService;

import org.springframework.web.bind.annotation.*;

@Tag(name = "10. AI Analysis & Validation", description = "AI analysis, reviews, evidence and revision.")
@RestController
@RequestMapping("/api/ai/review")
public class AiReviewReplayController {

    private final AiReviewReplayService replayService;

    public AiReviewReplayController(
            AiReviewReplayService replayService) {

        this.replayService = replayService;
    }

    @PostMapping("/replay")
    public AiReviewReplayService.ReplaySummary replay() {

        return replayService.replayAll();
    }
}
