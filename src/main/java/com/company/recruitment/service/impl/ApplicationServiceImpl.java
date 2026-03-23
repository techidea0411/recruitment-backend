package com.company.recruitment.service.impl;

import com.company.recruitment.dto.ApplicationDto;
import com.company.recruitment.dto.ApplicationRequest;
import com.company.recruitment.dto.ApplicationStageUpdateRequest;
import com.company.recruitment.dto.PageResponse;
import com.company.recruitment.entity.Application;
import com.company.recruitment.entity.Job;
import com.company.recruitment.entity.User;
import com.company.recruitment.enums.ApplicationStage;
import com.company.recruitment.enums.JobStatus;
import com.company.recruitment.enums.NotificationType;
import com.company.recruitment.exception.BadRequestException;
import com.company.recruitment.exception.DuplicateResourceException;
import com.company.recruitment.exception.ResourceNotFoundException;
import com.company.recruitment.mapper.ApplicationMapper;
import com.company.recruitment.repository.ApplicationRepository;
import com.company.recruitment.repository.JobRepository;
import com.company.recruitment.repository.UserRepository;
import com.company.recruitment.service.ApplicationService;
import com.company.recruitment.service.EmailService;
import com.company.recruitment.service.NotificationService;
import com.company.recruitment.util.FileStorageUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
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
public class ApplicationServiceImpl implements ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final JobRepository jobRepository;
    private final UserRepository userRepository;
    private final ApplicationMapper applicationMapper;
    private final FileStorageUtil fileStorageUtil;
    private final NotificationService notificationService;
    private final EmailService emailService;

    @Override
    public ApplicationDto apply(UUID candidateId, ApplicationRequest request, MultipartFile resume) {
        log.debug("Candidate {} applying for job {}", candidateId, request.getJobId());

        Job job = jobRepository.findById(request.getJobId())
                .orElseThrow(() -> new ResourceNotFoundException("Job not found with ID: " + request.getJobId()));

        if (job.getStatus() != JobStatus.PUBLISHED) {
            throw new BadRequestException("Job is not currently accepting applications");
        }

        if (applicationRepository.existsByJobIdAndCandidateId(request.getJobId(), candidateId)) {
            throw new DuplicateResourceException("You have already applied for this job");
        }

        User candidate = userRepository.findById(candidateId)
                .orElseThrow(() -> new ResourceNotFoundException("Candidate not found with ID: " + candidateId));

        String resumePath = null;
        if (resume != null && !resume.isEmpty()) {
            resumePath = fileStorageUtil.storeFile(resume, "resumes");
        }

        Application application = Application.builder()
                .job(job)
                .candidate(candidate)
                .resumePath(resumePath)
                .coverLetter(request.getCoverLetter())
                .stage(ApplicationStage.APPLIED)
                .build();

        Application savedApplication = applicationRepository.save(application);
        log.info("Application created successfully. ID: {}", savedApplication.getId());

        // Send notification to the job recruiter
        String candidateName = candidate.getFirstName() + " " + candidate.getLastName();
        notificationService.sendNotification(
                job.getRecruiter().getId(),
                "New Application Received",
                candidateName + " has applied for the position: " + job.getTitle(),
                NotificationType.APPLICATION_UPDATE,
                "/applications/" + savedApplication.getId()
        );

        return applicationMapper.toDto(savedApplication);
    }

    @Override
    @Transactional(readOnly = true)
    public ApplicationDto getApplicationById(UUID applicationId) {
        log.debug("Fetching application with ID: {}", applicationId);

        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found with ID: " + applicationId));

        return applicationMapper.toDto(application);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ApplicationDto> getApplicationsByJob(UUID jobId, int page, int size) {
        log.debug("Fetching applications for job ID: {}, page: {}, size: {}", jobId, page, size);

        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<Application> applicationPage = applicationRepository.findByJobId(jobId, pageable);

        List<ApplicationDto> content = applicationPage.getContent().stream()
                .map(applicationMapper::toDto)
                .collect(Collectors.toList());

        return toPageResponse(applicationPage, content);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ApplicationDto> getApplicationsByCandidate(UUID candidateId, int page, int size) {
        log.debug("Fetching applications for candidate ID: {}, page: {}, size: {}", candidateId, page, size);

        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<Application> applicationPage = applicationRepository.findByCandidateId(candidateId, pageable);

        List<ApplicationDto> content = applicationPage.getContent().stream()
                .map(applicationMapper::toDto)
                .collect(Collectors.toList());

        return toPageResponse(applicationPage, content);
    }

    @Override
    public ApplicationDto updateStage(UUID applicationId, ApplicationStageUpdateRequest request) {
        log.debug("Updating stage for application ID: {} to {}", applicationId, request.getStage());

        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found with ID: " + applicationId));

        application.setStage(request.getStage());
        if (request.getNotes() != null) {
            application.setRecruiterNotes(request.getNotes());
        }

        Application savedApplication = applicationRepository.save(application);
        log.info("Application stage updated to {} for ID: {}", request.getStage(), applicationId);

        // Send notification to the candidate
        User candidate = application.getCandidate();
        String jobTitle = application.getJob().getTitle();

        notificationService.sendNotification(
                candidate.getId(),
                "Application Status Updated",
                "Your application for " + jobTitle + " has been updated to: " + request.getStage().name(),
                NotificationType.STATUS_CHANGE,
                "/applications/" + applicationId
        );

        // Send email about status change
        String candidateName = candidate.getFirstName() + " " + candidate.getLastName();
        emailService.sendApplicationStatusEmail(
                candidate.getEmail(),
                candidateName,
                jobTitle,
                request.getStage().name()
        );

        return applicationMapper.toDto(savedApplication);
    }

    @Override
    public ApplicationDto rateCandidate(UUID applicationId, Integer rating) {
        log.debug("Rating candidate for application ID: {} with rating: {}", applicationId, rating);

        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found with ID: " + applicationId));

        if (rating < 1 || rating > 5) {
            throw new BadRequestException("Rating must be between 1 and 5");
        }

        application.setRating(rating);
        Application savedApplication = applicationRepository.save(application);

        log.info("Candidate rated successfully for application ID: {}", applicationId);
        return applicationMapper.toDto(savedApplication);
    }

    @Override
    public void withdrawApplication(UUID applicationId, UUID candidateId) {
        log.debug("Withdrawing application ID: {} by candidate ID: {}", applicationId, candidateId);

        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found with ID: " + applicationId));

        if (!application.getCandidate().getId().equals(candidateId)) {
            throw new BadRequestException("You can only withdraw your own applications");
        }

        if (application.getStage() != ApplicationStage.APPLIED && application.getStage() != ApplicationStage.SCREENING) {
            throw new BadRequestException("Application can only be withdrawn during APPLIED or SCREENING stages");
        }

        applicationRepository.delete(application);
        log.info("Application withdrawn successfully. ID: {}", applicationId);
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
