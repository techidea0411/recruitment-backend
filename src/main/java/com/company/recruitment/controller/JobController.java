package com.company.recruitment.controller;

import com.company.recruitment.dto.ApiResponse;
import com.company.recruitment.dto.JobDto;
import com.company.recruitment.dto.JobRequest;
import com.company.recruitment.dto.PageResponse;
import com.company.recruitment.service.JobService;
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
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/jobs")
@RequiredArgsConstructor
@Slf4j
public class JobController {

    private final JobService jobService;

    @GetMapping("/public")
    public ResponseEntity<ApiResponse<PageResponse<JobDto>>> getPublishedJobs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String search) {
        log.info("Fetching published jobs - page: {}, size: {}, search: {}", page, size, search);
        PageResponse<JobDto> response = jobService.getPublishedJobs(page, size, search);
        return ResponseEntity.ok(ApiResponse.success(response, "Jobs fetched successfully"));
    }

    @GetMapping("/public/{id}")
    public ResponseEntity<ApiResponse<JobDto>> getJobById(@PathVariable UUID id) {
        log.info("Fetching job by id: {}", id);
        JobDto response = jobService.getJobById(id);
        return ResponseEntity.ok(ApiResponse.success(response, "Job fetched successfully"));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('RECRUITER','ADMIN')")
    public ResponseEntity<ApiResponse<JobDto>> createJob(@Valid @RequestBody JobRequest request) {
        UUID recruiterId = SecurityUtil.getCurrentUserId();
        log.info("Creating job by recruiter: {}", recruiterId);
        JobDto response = jobService.createJob(recruiterId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Job created successfully"));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('RECRUITER','ADMIN')")
    public ResponseEntity<ApiResponse<JobDto>> updateJob(
            @PathVariable UUID id,
            @Valid @RequestBody JobRequest request) {
        log.info("Updating job: {}", id);
        JobDto response = jobService.updateJob(id, request);
        return ResponseEntity.ok(ApiResponse.success(response, "Job updated successfully"));
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('RECRUITER')")
    public ResponseEntity<ApiResponse<PageResponse<JobDto>>> getMyJobs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        UUID recruiterId = SecurityUtil.getCurrentUserId();
        log.info("Fetching jobs for recruiter: {}", recruiterId);
        PageResponse<JobDto> response = jobService.getRecruiterJobs(recruiterId, page, size);
        return ResponseEntity.ok(ApiResponse.success(response, "Jobs fetched successfully"));
    }

    @PutMapping("/{id}/publish")
    @PreAuthorize("hasAnyRole('RECRUITER','ADMIN')")
    public ResponseEntity<ApiResponse<Void>> publishJob(@PathVariable UUID id) {
        log.info("Publishing job: {}", id);
        jobService.publishJob(id);
        return ResponseEntity.ok(ApiResponse.success(null, "Job published successfully"));
    }

    @PutMapping("/{id}/unpublish")
    @PreAuthorize("hasAnyRole('RECRUITER','ADMIN')")
    public ResponseEntity<ApiResponse<Void>> unpublishJob(@PathVariable UUID id) {
        log.info("Unpublishing job: {}", id);
        jobService.unpublishJob(id);
        return ResponseEntity.ok(ApiResponse.success(null, "Job unpublished successfully"));
    }

    @PutMapping("/{id}/close")
    @PreAuthorize("hasAnyRole('RECRUITER','ADMIN')")
    public ResponseEntity<ApiResponse<Void>> closeJob(@PathVariable UUID id) {
        log.info("Closing job: {}", id);
        jobService.closeJob(id);
        return ResponseEntity.ok(ApiResponse.success(null, "Job closed successfully"));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('RECRUITER','ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteJob(@PathVariable UUID id) {
        log.info("Deleting job: {}", id);
        jobService.deleteJob(id);
        return ResponseEntity.ok(ApiResponse.success(null, "Job deleted successfully"));
    }

    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<PageResponse<JobDto>>> getAllJobs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {
        log.info("Fetching all jobs - page: {}, size: {}, sortBy: {}, direction: {}", page, size, sortBy, direction);
        PageResponse<JobDto> response = jobService.getAllJobs(page, size, sortBy, direction);
        return ResponseEntity.ok(ApiResponse.success(response, "Jobs fetched successfully"));
    }
}
