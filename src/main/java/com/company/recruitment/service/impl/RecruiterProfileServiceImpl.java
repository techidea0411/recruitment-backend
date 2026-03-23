package com.company.recruitment.service.impl;

import com.company.recruitment.dto.RecruiterProfileDto;
import com.company.recruitment.dto.RecruiterProfileUpdateRequest;
import com.company.recruitment.entity.RecruiterProfile;
import com.company.recruitment.entity.User;
import com.company.recruitment.exception.ResourceNotFoundException;
import com.company.recruitment.repository.RecruiterProfileRepository;
import com.company.recruitment.repository.UserRepository;
import com.company.recruitment.service.RecruiterProfileService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional
@Slf4j
@RequiredArgsConstructor
public class RecruiterProfileServiceImpl implements RecruiterProfileService {

    private final RecruiterProfileRepository recruiterProfileRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public RecruiterProfileDto getProfileByUserId(UUID userId) {
        log.debug("Fetching recruiter profile for user ID: {}", userId);

        RecruiterProfile profile = recruiterProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Recruiter profile not found for user ID: " + userId));

        return mapToDto(profile);
    }

    @Override
    public RecruiterProfileDto updateProfile(UUID userId, RecruiterProfileUpdateRequest request) {
        log.debug("Updating recruiter profile for user ID: {}", userId);

        RecruiterProfile profile = recruiterProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Recruiter profile not found for user ID: " + userId));

        if (request.getDepartment() != null) {
            profile.setDepartment(request.getDepartment());
        }
        if (request.getDesignation() != null) {
            profile.setDesignation(request.getDesignation());
        }
        if (request.getBio() != null) {
            profile.setBio(request.getBio());
        }

        RecruiterProfile savedProfile = recruiterProfileRepository.save(profile);
        log.info("Recruiter profile updated successfully for user ID: {}", userId);

        return mapToDto(savedProfile);
    }

    private RecruiterProfileDto mapToDto(RecruiterProfile profile) {
        User user = profile.getUser();
        return RecruiterProfileDto.builder()
                .id(profile.getId())
                .userId(user.getId())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .email(user.getEmail())
                .department(profile.getDepartment())
                .designation(profile.getDesignation())
                .bio(profile.getBio())
                .createdAt(profile.getCreatedAt())
                .build();
    }
}
