package com.company.recruitment.service.impl;

import com.company.recruitment.dto.CandidateProfileDto;
import com.company.recruitment.dto.CandidateProfileUpdateRequest;
import com.company.recruitment.dto.EducationDto;
import com.company.recruitment.dto.EducationRequest;
import com.company.recruitment.dto.ExperienceDto;
import com.company.recruitment.dto.ExperienceRequest;
import com.company.recruitment.dto.PageResponse;
import com.company.recruitment.entity.CandidateProfile;
import com.company.recruitment.entity.Education;
import com.company.recruitment.entity.Experience;
import com.company.recruitment.exception.BadRequestException;
import com.company.recruitment.exception.ResourceNotFoundException;
import com.company.recruitment.mapper.CandidateProfileMapper;
import com.company.recruitment.mapper.EducationMapper;
import com.company.recruitment.mapper.ExperienceMapper;
import com.company.recruitment.repository.CandidateProfileRepository;
import com.company.recruitment.repository.EducationRepository;
import com.company.recruitment.repository.ExperienceRepository;
import com.company.recruitment.repository.UserRepository;
import com.company.recruitment.service.CandidateProfileService;
import com.company.recruitment.util.FileStorageUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
@Slf4j
@RequiredArgsConstructor
public class CandidateProfileServiceImpl implements CandidateProfileService {

    private final CandidateProfileRepository candidateProfileRepository;
    private final UserRepository userRepository;
    private final EducationRepository educationRepository;
    private final ExperienceRepository experienceRepository;
    private final CandidateProfileMapper candidateProfileMapper;
    private final EducationMapper educationMapper;
    private final ExperienceMapper experienceMapper;
    private final FileStorageUtil fileStorageUtil;

    @Override
    @Transactional(readOnly = true)
    public CandidateProfileDto getProfileByUserId(UUID userId) {
        log.debug("Fetching candidate profile for user ID: {}", userId);

        CandidateProfile profile = candidateProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Candidate profile not found for user ID: " + userId));

        return candidateProfileMapper.toDto(profile);
    }

    @Override
    public CandidateProfileDto updateProfile(UUID userId, CandidateProfileUpdateRequest request) {
        log.debug("Updating candidate profile for user ID: {}", userId);

        CandidateProfile profile = candidateProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Candidate profile not found for user ID: " + userId));

        if (request.getHeadline() != null) {
            profile.setHeadline(request.getHeadline());
        }
        if (request.getSummary() != null) {
            profile.setSummary(request.getSummary());
        }
        if (request.getSkills() != null) {
            profile.setSkills(request.getSkills());
        }
        if (request.getExperienceYears() != null) {
            profile.setExperienceYears(request.getExperienceYears());
        }
        if (request.getCurrentCompany() != null) {
            profile.setCurrentCompany(request.getCurrentCompany());
        }
        if (request.getCurrentTitle() != null) {
            profile.setCurrentTitle(request.getCurrentTitle());
        }
        if (request.getPortfolioUrl() != null) {
            profile.setPortfolioUrl(request.getPortfolioUrl());
        }
        if (request.getLinkedinUrl() != null) {
            profile.setLinkedinUrl(request.getLinkedinUrl());
        }
        if (request.getGithubUrl() != null) {
            profile.setGithubUrl(request.getGithubUrl());
        }
        if (request.getCity() != null) {
            profile.setCity(request.getCity());
        }
        if (request.getState() != null) {
            profile.setState(request.getState());
        }
        if (request.getCountry() != null) {
            profile.setCountry(request.getCountry());
        }

        CandidateProfile savedProfile = candidateProfileRepository.save(profile);
        log.info("Candidate profile updated successfully for user ID: {}", userId);

        return candidateProfileMapper.toDto(savedProfile);
    }

    @Override
    public String uploadResume(UUID userId, MultipartFile file) {
        log.debug("Uploading resume for user ID: {}", userId);

        CandidateProfile profile = candidateProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Candidate profile not found for user ID: " + userId));

        String resumePath = fileStorageUtil.storeFile(file, "resumes");
        profile.setResumePath(resumePath);
        candidateProfileRepository.save(profile);

        log.info("Resume uploaded successfully for user ID: {}. Path: {}", userId, resumePath);
        return resumePath;
    }

    @Override
    public EducationDto addEducation(UUID userId, EducationRequest request) {
        log.debug("Adding education for user ID: {}", userId);

        CandidateProfile profile = candidateProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Candidate profile not found for user ID: " + userId));

        Education education = educationMapper.toEntity(request);
        education.setCandidateProfile(profile);

        Education savedEducation = educationRepository.save(education);
        log.info("Education added successfully for user ID: {}", userId);

        return educationMapper.toDto(savedEducation);
    }

    @Override
    public EducationDto updateEducation(UUID userId, UUID educationId, EducationRequest request) {
        log.debug("Updating education ID: {} for user ID: {}", educationId, userId);

        CandidateProfile profile = candidateProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Candidate profile not found for user ID: " + userId));

        Education education = educationRepository.findById(educationId)
                .orElseThrow(() -> new ResourceNotFoundException("Education not found with ID: " + educationId));

        if (!education.getCandidateProfile().getId().equals(profile.getId())) {
            throw new BadRequestException("Education does not belong to the user's profile");
        }

        if (request.getInstitution() != null) {
            education.setInstitution(request.getInstitution());
        }
        if (request.getDegree() != null) {
            education.setDegree(request.getDegree());
        }
        if (request.getFieldOfStudy() != null) {
            education.setFieldOfStudy(request.getFieldOfStudy());
        }
        if (request.getStartDate() != null) {
            education.setStartDate(request.getStartDate());
        }
        if (request.getEndDate() != null) {
            education.setEndDate(request.getEndDate());
        }
        if (request.getGrade() != null) {
            education.setGrade(request.getGrade());
        }

        Education savedEducation = educationRepository.save(education);
        log.info("Education updated successfully. ID: {}", educationId);

        return educationMapper.toDto(savedEducation);
    }

    @Override
    public void deleteEducation(UUID userId, UUID educationId) {
        log.debug("Deleting education ID: {} for user ID: {}", educationId, userId);

        CandidateProfile profile = candidateProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Candidate profile not found for user ID: " + userId));

        Education education = educationRepository.findById(educationId)
                .orElseThrow(() -> new ResourceNotFoundException("Education not found with ID: " + educationId));

        if (!education.getCandidateProfile().getId().equals(profile.getId())) {
            throw new BadRequestException("Education does not belong to the user's profile");
        }

        educationRepository.delete(education);
        log.info("Education deleted successfully. ID: {}", educationId);
    }

    @Override
    public ExperienceDto addExperience(UUID userId, ExperienceRequest request) {
        log.debug("Adding experience for user ID: {}", userId);

        CandidateProfile profile = candidateProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Candidate profile not found for user ID: " + userId));

        Experience experience = experienceMapper.toEntity(request);
        experience.setCandidateProfile(profile);

        Experience savedExperience = experienceRepository.save(experience);
        log.info("Experience added successfully for user ID: {}", userId);

        return experienceMapper.toDto(savedExperience);
    }

    @Override
    public ExperienceDto updateExperience(UUID userId, UUID experienceId, ExperienceRequest request) {
        log.debug("Updating experience ID: {} for user ID: {}", experienceId, userId);

        CandidateProfile profile = candidateProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Candidate profile not found for user ID: " + userId));

        Experience experience = experienceRepository.findById(experienceId)
                .orElseThrow(() -> new ResourceNotFoundException("Experience not found with ID: " + experienceId));

        if (!experience.getCandidateProfile().getId().equals(profile.getId())) {
            throw new BadRequestException("Experience does not belong to the user's profile");
        }

        if (request.getCompany() != null) {
            experience.setCompany(request.getCompany());
        }
        if (request.getTitle() != null) {
            experience.setTitle(request.getTitle());
        }
        if (request.getLocation() != null) {
            experience.setLocation(request.getLocation());
        }
        if (request.getStartDate() != null) {
            experience.setStartDate(request.getStartDate());
        }
        if (request.getEndDate() != null) {
            experience.setEndDate(request.getEndDate());
        }
        experience.setCurrent(request.isCurrent());
        if (request.getDescription() != null) {
            experience.setDescription(request.getDescription());
        }

        Experience savedExperience = experienceRepository.save(experience);
        log.info("Experience updated successfully. ID: {}", experienceId);

        return experienceMapper.toDto(savedExperience);
    }

    @Override
    public void deleteExperience(UUID userId, UUID experienceId) {
        log.debug("Deleting experience ID: {} for user ID: {}", experienceId, userId);

        CandidateProfile profile = candidateProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Candidate profile not found for user ID: " + userId));

        Experience experience = experienceRepository.findById(experienceId)
                .orElseThrow(() -> new ResourceNotFoundException("Experience not found with ID: " + experienceId));

        if (!experience.getCandidateProfile().getId().equals(profile.getId())) {
            throw new BadRequestException("Experience does not belong to the user's profile");
        }

        experienceRepository.delete(experience);
        log.info("Experience deleted successfully. ID: {}", experienceId);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<CandidateProfileDto> searchCandidates(String keyword, int page, int size) {
        log.debug("Searching candidates with keyword: {}, page: {}, size: {}", keyword, page, size);

        Pageable pageable = PageRequest.of(page, size);
        Page<CandidateProfile> profilePage = candidateProfileRepository.searchBySkills(keyword, pageable);

        List<CandidateProfileDto> content = profilePage.getContent().stream()
                .map(candidateProfileMapper::toDto)
                .collect(Collectors.toList());

        return toPageResponse(profilePage, content);
    }

    private <T> PageResponse<T> toPageResponse(Page<?> page, List<T> content) {
        return PageResponse.<T>builder()
                .content(content)
                .page(page.getNumber())
                .size(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .last(page.isLast())
                .build();
    }
}
