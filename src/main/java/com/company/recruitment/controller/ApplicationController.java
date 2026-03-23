package com.company.recruitment.controller;

import com.company.recruitment.dto.ApiResponse;
import com.company.recruitment.dto.ApplicationDto;
import com.company.recruitment.dto.ApplicationRequest;
import com.company.recruitment.dto.ApplicationStageUpdateRequest;
import com.company.recruitment.dto.PageResponse;
import com.company.recruitment.service.ApplicationService;
import com.company.recruitment.util.SecurityUtil;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/applications")
@RequiredArgsConstructor
@Slf4j
public class ApplicationController {

    private final ApplicationService applicationService;

    @PostMapping
    @PreAuthorize("hasRole('CANDIDATE')")
    public ResponseEntity<ApiResponse<ApplicationDto>> apply(
            @Valid @RequestPart("application") ApplicationRequest request,
            @RequestPart(value = "resume", required = false) MultipartFile resume) {
        UUID candidateId = SecurityUtil.getCurrentUserId();
        log.info("Candidate {} applying for job: {}", candidateId, request.getJobId());
        ApplicationDto response = applicationService.apply(candidateId, request, resume);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Application submitted successfully"));
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('CANDIDATE')")
    public ResponseEntity<ApiResponse<PageResponse<ApplicationDto>>> getMyApplications(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        UUID candidateId = SecurityUtil.getCurrentUserId();
        log.info("Fetching applications for candidate: {}", candidateId);
        PageResponse<ApplicationDto> response = applicationService.getApplicationsByCandidate(candidateId, page, size);
        return ResponseEntity.ok(ApiResponse.success(response, "Applications fetched successfully"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ApplicationDto>> getApplicationById(@PathVariable UUID id) {
        log.info("Fetching application by id: {}", id);
        ApplicationDto response = applicationService.getApplicationById(id);
        return ResponseEntity.ok(ApiResponse.success(response, "Application fetched successfully"));
    }

    @GetMapping("/job/{jobId}")
    @PreAuthorize("hasAnyRole('RECRUITER','ADMIN')")
    public ResponseEntity<ApiResponse<PageResponse<ApplicationDto>>> getApplicationsByJob(
            @PathVariable UUID jobId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        log.info("Fetching applications for job: {}", jobId);
        PageResponse<ApplicationDto> response = applicationService.getApplicationsByJob(jobId, page, size);
        return ResponseEntity.ok(ApiResponse.success(response, "Applications fetched successfully"));
    }

    @PutMapping("/{id}/stage")
    @PreAuthorize("hasAnyRole('RECRUITER','ADMIN')")
    public ResponseEntity<ApiResponse<ApplicationDto>> updateStage(
            @PathVariable UUID id,
            @Valid @RequestBody ApplicationStageUpdateRequest request) {
        log.info("Updating stage for application: {}", id);
        ApplicationDto response = applicationService.updateStage(id, request);
        return ResponseEntity.ok(ApiResponse.success(response, "Application stage updated successfully"));
    }

    @PutMapping("/{id}/rate")
    @PreAuthorize("hasAnyRole('RECRUITER','ADMIN')")
    public ResponseEntity<ApiResponse<ApplicationDto>> rateCandidate(
            @PathVariable UUID id,
            @RequestParam Integer rating) {
        log.info("Rating candidate for application: {} with rating: {}", id, rating);
        ApplicationDto response = applicationService.rateCandidate(id, rating);
        return ResponseEntity.ok(ApiResponse.success(response, "Candidate rated successfully"));
    }

    @DeleteMapping("/{id}/withdraw")
    @PreAuthorize("hasRole('CANDIDATE')")
    public ResponseEntity<ApiResponse<Void>> withdrawApplication(@PathVariable UUID id) {
        UUID candidateId = SecurityUtil.getCurrentUserId();
        log.info("Candidate {} withdrawing application: {}", candidateId, id);
        applicationService.withdrawApplication(id, candidateId);
        return ResponseEntity.ok(ApiResponse.success(null, "Application withdrawn successfully"));
    }
}
