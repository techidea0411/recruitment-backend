package com.company.recruitment.controller;

import com.company.recruitment.dto.ApiResponse;
import com.company.recruitment.dto.RecruiterProfileDto;
import com.company.recruitment.dto.RecruiterProfileUpdateRequest;
import com.company.recruitment.service.RecruiterProfileService;
import com.company.recruitment.util.SecurityUtil;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/recruiters")
@RequiredArgsConstructor
@Slf4j
public class RecruiterProfileController {

    private final RecruiterProfileService recruiterProfileService;

    @GetMapping("/me")
    @PreAuthorize("hasRole('RECRUITER')")
    public ResponseEntity<ApiResponse<RecruiterProfileDto>> getMyProfile() {
        UUID userId = SecurityUtil.getCurrentUserId();
        log.info("Fetching recruiter profile for user: {}", userId);
        RecruiterProfileDto response = recruiterProfileService.getProfileByUserId(userId);
        return ResponseEntity.ok(ApiResponse.success(response, "Profile fetched successfully"));
    }

    @GetMapping("/{userId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<RecruiterProfileDto>> getProfile(@PathVariable UUID userId) {
        log.info("Fetching recruiter profile for user: {}", userId);
        RecruiterProfileDto response = recruiterProfileService.getProfileByUserId(userId);
        return ResponseEntity.ok(ApiResponse.success(response, "Profile fetched successfully"));
    }

    @PutMapping("/me")
    @PreAuthorize("hasRole('RECRUITER')")
    public ResponseEntity<ApiResponse<RecruiterProfileDto>> updateMyProfile(
            @Valid @RequestBody RecruiterProfileUpdateRequest request) {
        UUID userId = SecurityUtil.getCurrentUserId();
        log.info("Updating recruiter profile for user: {}", userId);
        RecruiterProfileDto response = recruiterProfileService.updateProfile(userId, request);
        return ResponseEntity.ok(ApiResponse.success(response, "Profile updated successfully"));
    }
}
