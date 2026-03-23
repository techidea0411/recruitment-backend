package com.company.recruitment.service.impl;

import com.company.recruitment.dto.InterviewDto;
import com.company.recruitment.dto.InterviewFeedbackRequest;
import com.company.recruitment.dto.InterviewRequest;
import com.company.recruitment.dto.PageResponse;
import com.company.recruitment.entity.Application;
import com.company.recruitment.entity.Interview;
import com.company.recruitment.entity.User;
import com.company.recruitment.enums.InterviewStatus;
import com.company.recruitment.enums.NotificationType;
import com.company.recruitment.exception.ResourceNotFoundException;
import com.company.recruitment.mapper.InterviewMapper;
import com.company.recruitment.repository.ApplicationRepository;
import com.company.recruitment.repository.InterviewRepository;
import com.company.recruitment.service.EmailService;
import com.company.recruitment.service.InterviewService;
import com.company.recruitment.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
@Slf4j
@RequiredArgsConstructor
public class InterviewServiceImpl implements InterviewService {

    private final InterviewRepository interviewRepository;
    private final ApplicationRepository applicationRepository;
    private final InterviewMapper interviewMapper;
    private final NotificationService notificationService;
    private final EmailService emailService;

    @Override
    public InterviewDto scheduleInterview(InterviewRequest request) {
        log.debug("Scheduling interview for application ID: {}", request.getApplicationId());

        Application application = applicationRepository.findById(request.getApplicationId())
                .orElseThrow(() -> new ResourceNotFoundException("Application not found with ID: " + request.getApplicationId()));

        Interview interview = Interview.builder()
                .application(application)
                .scheduledAt(request.getScheduledAt())
                .duration(request.getDuration())
                .interviewType(request.getInterviewType())
                .meetingLink(request.getMeetingLink())
                .location(request.getLocation())
                .interviewerName(request.getInterviewerName())
                .interviewerEmail(request.getInterviewerEmail())
                .status(InterviewStatus.SCHEDULED)
                .build();

        Interview savedInterview = interviewRepository.save(interview);
        log.info("Interview scheduled successfully. ID: {}", savedInterview.getId());

        // Send notification to the candidate
        User candidate = application.getCandidate();
        String jobTitle = application.getJob().getTitle();
        String candidateName = candidate.getFirstName() + " " + candidate.getLastName();

        notificationService.sendNotification(
                candidate.getId(),
                "Interview Scheduled",
                "An interview has been scheduled for the position: " + jobTitle + " on " + request.getScheduledAt(),
                NotificationType.INTERVIEW_SCHEDULED,
                "/interviews/" + savedInterview.getId()
        );

        // Send interview scheduled email
        emailService.sendInterviewScheduledEmail(
                candidate.getEmail(),
                candidateName,
                jobTitle,
                request.getScheduledAt(),
                request.getInterviewType().name()
        );

        return interviewMapper.toDto(savedInterview);
    }

    @Override
    @Transactional(readOnly = true)
    public InterviewDto getInterviewById(UUID interviewId) {
        log.debug("Fetching interview with ID: {}", interviewId);

        Interview interview = interviewRepository.findById(interviewId)
                .orElseThrow(() -> new ResourceNotFoundException("Interview not found with ID: " + interviewId));

        return interviewMapper.toDto(interview);
    }

    @Override
    @Transactional(readOnly = true)
    public List<InterviewDto> getInterviewsByApplication(UUID applicationId) {
        log.debug("Fetching interviews for application ID: {}", applicationId);

        List<Interview> interviews = interviewRepository.findByApplicationId(applicationId);

        return interviews.stream()
                .map(interviewMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<InterviewDto> getRecruiterInterviews(UUID recruiterId, int page, int size) {
        log.debug("Fetching interviews for recruiter ID: {}, page: {}, size: {}", recruiterId, page, size);

        Pageable pageable = PageRequest.of(page, size, Sort.by("scheduledAt").descending());
        Page<Interview> interviewPage = interviewRepository.findByApplicationJobRecruiterId(recruiterId, pageable);

        List<InterviewDto> content = interviewPage.getContent().stream()
                .map(interviewMapper::toDto)
                .collect(Collectors.toList());

        return toPageResponse(interviewPage, content);
    }

    @Override
    public InterviewDto updateInterview(UUID interviewId, InterviewRequest request) {
        log.debug("Updating interview ID: {}", interviewId);

        Interview interview = interviewRepository.findById(interviewId)
                .orElseThrow(() -> new ResourceNotFoundException("Interview not found with ID: " + interviewId));

        if (request.getScheduledAt() != null) {
            interview.setScheduledAt(request.getScheduledAt());
        }
        if (request.getDuration() != null) {
            interview.setDuration(request.getDuration());
        }
        if (request.getInterviewType() != null) {
            interview.setInterviewType(request.getInterviewType());
        }
        if (request.getMeetingLink() != null) {
            interview.setMeetingLink(request.getMeetingLink());
        }
        if (request.getLocation() != null) {
            interview.setLocation(request.getLocation());
        }
        if (request.getInterviewerName() != null) {
            interview.setInterviewerName(request.getInterviewerName());
        }
        if (request.getInterviewerEmail() != null) {
            interview.setInterviewerEmail(request.getInterviewerEmail());
        }

        Interview savedInterview = interviewRepository.save(interview);
        log.info("Interview updated successfully. ID: {}", interviewId);

        return interviewMapper.toDto(savedInterview);
    }

    @Override
    public InterviewDto addFeedback(UUID interviewId, InterviewFeedbackRequest request) {
        log.debug("Adding feedback for interview ID: {}", interviewId);

        Interview interview = interviewRepository.findById(interviewId)
                .orElseThrow(() -> new ResourceNotFoundException("Interview not found with ID: " + interviewId));

        if (request.getFeedback() != null) {
            interview.setFeedback(request.getFeedback());
        }
        if (request.getInterviewRating() != null) {
            interview.setInterviewRating(request.getInterviewRating());
        }
        interview.setStatus(InterviewStatus.COMPLETED);

        Interview savedInterview = interviewRepository.save(interview);
        log.info("Feedback added successfully for interview ID: {}", interviewId);

        return interviewMapper.toDto(savedInterview);
    }

    @Override
    public void cancelInterview(UUID interviewId) {
        log.debug("Cancelling interview ID: {}", interviewId);

        Interview interview = interviewRepository.findById(interviewId)
                .orElseThrow(() -> new ResourceNotFoundException("Interview not found with ID: " + interviewId));

        interview.setStatus(InterviewStatus.CANCELLED);
        interviewRepository.save(interview);
        log.info("Interview cancelled successfully. ID: {}", interviewId);

        // Send notification to the candidate
        User candidate = interview.getApplication().getCandidate();
        String jobTitle = interview.getApplication().getJob().getTitle();

        notificationService.sendNotification(
                candidate.getId(),
                "Interview Cancelled",
                "Your interview for the position: " + jobTitle + " has been cancelled",
                NotificationType.INTERVIEW_SCHEDULED,
                "/interviews/" + interviewId
        );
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
