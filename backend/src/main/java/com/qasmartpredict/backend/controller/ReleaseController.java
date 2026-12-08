package com.qasmartpredict.backend.controller;

import io.swagger.v3.oas.annotations.Operation;

import io.swagger.v3.oas.annotations.tags.Tag;

import com.qasmartpredict.backend.dto.CreateReleaseRequest;
import com.qasmartpredict.backend.dto.ReleaseDto;
import com.qasmartpredict.backend.service.ReleaseService;
import com.qasmartpredict.backend.dto.ReleaseQualityDto;
import com.qasmartpredict.backend.service.ReleaseQualityService;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Tag(name = "01. Application & Release Management", description = "Manage applications and software releases.")
@RestController
@RequestMapping("/api/releases")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ReleaseController {

    private final ReleaseService releaseService;
    private final ReleaseQualityService releaseQualityService;
    @Operation(
        summary = "List software releases",
        description = "Retrieve the available software releases."
    )
    @GetMapping
    public List<ReleaseDto> getAllReleases() {
        return releaseService.findAll();
    }

    @Operation(
        summary = "Retrieve release details",
        description = "Retrieve a software release by its unique identifier."
    )
    @GetMapping("/{id}")
    public ReleaseDto getRelease(
            @PathVariable UUID id) {

        return releaseService.findById(id);
    }
	
	@Operation(
	    summary = "Retrieve release quality",
	    description = "Calculate and retrieve quality information for a selected release."
	)
	@GetMapping("/{id}/quality")
public ReleaseQualityDto getReleaseQuality(
        @PathVariable UUID id) {

    return releaseQualityService.calculate(id);
}

    @Operation(
        summary = "Create software release",
        description = "Register a new software release."
    )
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReleaseDto createRelease(
            @RequestBody CreateReleaseRequest request) {

        return releaseService.create(request);
    }
}