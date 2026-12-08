package com.qasmartpredict.backend.controller;

import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "12. System Health & Diagnostics", description = "Health checks and AI diagnostic endpoints.")
@RestController
public class HealthController {

    @GetMapping("/health")
    public String health() {
        return "QA SmartPredict OK";
    }
}