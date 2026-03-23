package com.company.recruitment.controller;

import com.company.recruitment.dto.ApiResponse;
import com.company.recruitment.dto.CandidateProfileDto;
import com.company.recruitment.dto.CandidateProfileUpdateRequest;
import com.company.recruitment.dto.EducationDto;
import com.company.recruitment.dto.EducationRequest;
import com.company.recruitment.dto.ExperienceDto;
import com.company.recruitment.dto.ExperienceRequest;
import com.company.recruitment.dto.PageResponse;
import com.company.recruitment.service.CandidateProfileService;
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
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/candidates")
@RequiredArgsConstructor
@Slf4j
public class CandidateProfileController {

    private final CandidateProfileService candidateProfileService;

    @GetMapping("/me")
    @PreAuthorize("hasRole('CANDIDATE')")
    public ResponseEntity<ApiResponse<CandidateProfileDto>> getMyProfile() {
        UUID userId = SecurityUtil.getCurrentUserId();
        log.info("Fetching candidate profile for user: {}", userId);
        CandidateProfileDto response = candidateProfileService.getProfileByUserId(userId);
        return ResponseEntity.ok(ApiResponse.success(response, "Profile fetched successfully"));
    }

    @GetMapping("/{userId}")
    @PreAuthorize("hasAnyRole('ADMIN','RECRUITER')")
    public ResponseEntity<ApiResponse<CandidateProfileDto>> getProfile(@PathVariable UUID userId) {
        log.info("Fetching candidate profile for user: {}", userId);
        CandidateProfileDto response = candidateProfileService.getProfileByUserId(userId);
        return ResponseEntity.ok(ApiResponse.success(response, "Profile fetched successfully"));
    }

    @PutMapping("/me")
    @PreAuthorize("hasRole('CANDIDATE')")
    public ResponseEntity<ApiResponse<CandidateProfileDto>> updateMyProfile(
            @Valid @RequestBody CandidateProfileUpdateRequest request) {
        UUID userId = SecurityUtil.getCurrentUserId();
        log.info("Updating candidate profile for user: {}", userId);
        CandidateProfileDto response = candidateProfileService.updateProfile(userId, request);
        return ResponseEntity.ok(ApiResponse.success(response, "Profile updated successfully"));
    }

    @PostMapping("/me/resume")
    @PreAuthorize("hasRole('CANDIDATE')")
    public ResponseEntity<ApiResponse<String>> uploadResume(@RequestParam("file") MultipartFile file) {
        UUID userId = SecurityUtil.getCurrentUserId();
        log.info("Uploading resume for user: {}", userId);
        String resumeUrl = candidateProfileService.uploadResume(userId, file);
        return ResponseEntity.ok(ApiResponse.success(resumeUrl, "Resume uploaded successfully"));
    }

    @PostMapping("/me/education")
    @PreAuthorize("hasRole('CANDIDATE')")
    public ResponseEntity<ApiResponse<EducationDto>> addEducation(
            @Valid @RequestBody EducationRequest request) {
        UUID userId = SecurityUtil.getCurrentUserId();
        log.info("Adding education for user: {}", userId);
        EducationDto response = candidateProfileService.addEducation(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Education added successfully"));
    }

    @PutMapping("/me/education/{id}")
    @PreAuthorize("hasRole('CANDIDATE')")
    public ResponseEntity<ApiResponse<EducationDto>> updateEducation(
            @PathVariable UUID id,
            @Valid @RequestBody EducationRequest request) {
        UUID userId = SecurityUtil.getCurrentUserId();
        log.info("Updating education {} for user: {}", id, userId);
        EducationDto response = candidateProfileService.updateEducation(userId, id, request);
        return ResponseEntity.ok(ApiResponse.success(response, "Education updated successfully"));
    }

    @DeleteMapping("/me/education/{id}")
    @PreAuthorize("hasRole('CANDIDATE')")
    public ResponseEntity<ApiResponse<Void>> deleteEducation(@PathVariable UUID id) {
        UUID userId = SecurityUtil.getCurrentUserId();
        log.info("Deleting education {} for user: {}", id, userId);
        candidateProfileService.deleteEducation(userId, id);
        return ResponseEntity.ok(ApiResponse.success(null, "Education deleted successfully"));
    }

    @PostMapping("/me/experience")
    @PreAuthorize("hasRole('CANDIDATE')")
    public ResponseEntity<ApiResponse<ExperienceDto>> addExperience(
            @Valid @RequestBody ExperienceRequest request) {
        UUID userId = SecurityUtil.getCurrentUserId();
        log.info("Adding experience for user: {}", userId);
        ExperienceDto response = candidateProfileService.addExperience(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Experience added successfully"));
    }

    @PutMapping("/me/experience/{id}")
    @PreAuthorize("hasRole('CANDIDATE')")
    public ResponseEntity<ApiResponse<ExperienceDto>> updateExperience(
            @PathVariable UUID id,
            @Valid @RequestBody ExperienceRequest request) {
        UUID userId = SecurityUtil.getCurrentUserId();
        log.info("Updating experience {} for user: {}", id, userId);
        ExperienceDto response = candidateProfileService.updateExperience(userId, id, request);
        return ResponseEntity.ok(ApiResponse.success(response, "Experience updated successfully"));
    }

    @DeleteMapping("/me/experience/{id}")
    @PreAuthorize("hasRole('CANDIDATE')")
    public ResponseEntity<ApiResponse<Void>> deleteExperience(@PathVariable UUID id) {
        UUID userId = SecurityUtil.getCurrentUserId();
        log.info("Deleting experience {} for user: {}", id, userId);
        candidateProfileService.deleteExperience(userId, id);
        return ResponseEntity.ok(ApiResponse.success(null, "Experience deleted successfully"));
    }

    @GetMapping("/search")
    @PreAuthorize("hasAnyRole('ADMIN','RECRUITER')")
    public ResponseEntity<ApiResponse<PageResponse<CandidateProfileDto>>> searchCandidates(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        log.info("Searching candidates with keyword: {} - page: {}, size: {}", keyword, page, size);
        PageResponse<CandidateProfileDto> response = candidateProfileService.searchCandidates(keyword, page, size);
        return ResponseEntity.ok(ApiResponse.success(response, "Candidates fetched successfully"));
    }
}
