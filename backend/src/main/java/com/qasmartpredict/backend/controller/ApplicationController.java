package com.qasmartpredict.backend.controller;

import io.swagger.v3.oas.annotations.tags.Tag;

import com.qasmartpredict.backend.domain.ApplicationEntity;
import com.qasmartpredict.backend.service.ApplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "01. Application & Release Management", description = "Manage applications and software releases.")
@RestController
@RequestMapping("/api/applications")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ApplicationController {

    private final ApplicationService applicationService;

    @GetMapping
    public List<ApplicationEntity> getAllApplications() {
        return applicationService.findAll();
    }
}