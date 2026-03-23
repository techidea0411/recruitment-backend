package com.company.recruitment.service;

import com.company.recruitment.dto.CandidateProfileDto;
import com.company.recruitment.dto.CandidateProfileUpdateRequest;
import com.company.recruitment.dto.EducationDto;
import com.company.recruitment.dto.EducationRequest;
import com.company.recruitment.dto.ExperienceDto;
import com.company.recruitment.dto.ExperienceRequest;
import com.company.recruitment.dto.PageResponse;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

public interface CandidateProfileService {

    CandidateProfileDto getProfileByUserId(UUID userId);

    CandidateProfileDto updateProfile(UUID userId, CandidateProfileUpdateRequest request);

    String uploadResume(UUID userId, MultipartFile file);

    EducationDto addEducation(UUID userId, EducationRequest request);

    EducationDto updateEducation(UUID userId, UUID educationId, EducationRequest request);

    void deleteEducation(UUID userId, UUID educationId);

    ExperienceDto addExperience(UUID userId, ExperienceRequest request);

    ExperienceDto updateExperience(UUID userId, UUID experienceId, ExperienceRequest request);

    void deleteExperience(UUID userId, UUID experienceId);

    PageResponse<CandidateProfileDto> searchCandidates(String keyword, int page, int size);
}
