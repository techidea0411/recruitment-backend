package com.company.recruitment.service.impl;

import com.company.recruitment.dto.JobDto;
import com.company.recruitment.dto.JobRequest;
import com.company.recruitment.dto.PageResponse;
import com.company.recruitment.entity.Job;
import com.company.recruitment.entity.User;
import com.company.recruitment.enums.JobStatus;
import com.company.recruitment.exception.BadRequestException;
import com.company.recruitment.exception.ResourceNotFoundException;
import com.company.recruitment.mapper.JobMapper;
import com.company.recruitment.repository.JobRepository;
import com.company.recruitment.repository.UserRepository;
import com.company.recruitment.service.JobService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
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
public class JobServiceImpl implements JobService {

    private final JobRepository jobRepository;
    private final UserRepository userRepository;
    private final JobMapper jobMapper;

    @Override
    public JobDto createJob(UUID recruiterId, JobRequest request) {
        log.info("Creating new job by recruiter: {}", recruiterId);

        User recruiter = userRepository.findById(recruiterId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + recruiterId));

        Job job = jobMapper.toEntity(request);
        job.setRecruiter(recruiter);
        job.setStatus(JobStatus.DRAFT);

        job = jobRepository.save(job);
        log.info("Job created successfully with id: {}", job.getId());

        return jobMapper.toDto(job);
    }

    @Override
    public JobDto updateJob(UUID jobId, JobRequest request) {
        log.info("Updating job with id: {}", jobId);

        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found with id: " + jobId));

        job.setTitle(request.getTitle());
        job.setDepartment(request.getDepartment());
        job.setLocation(request.getLocation());
        job.setEmploymentType(request.getEmploymentType());
        job.setSalaryMin(request.getSalaryMin());
        job.setSalaryMax(request.getSalaryMax());
        job.setDescription(request.getDescription());
        job.setRequiredSkills(request.getRequiredSkills());
        job.setExperienceLevel(request.getExperienceLevel());
        job.setDeadline(request.getDeadline());

        job = jobRepository.save(job);
        log.info("Job updated successfully with id: {}", jobId);

        return jobMapper.toDto(job);
    }

    @Override
    @Transactional(readOnly = true)
    public JobDto getJobById(UUID jobId) {
        log.info("Fetching job by id: {}", jobId);

        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found with id: " + jobId));

        return jobMapper.toDto(job);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<JobDto> getAllJobs(int page, int size, String sortBy, String direction) {
        log.info("Fetching all jobs - page: {}, size: {}, sortBy: {}, direction: {}", page, size, sortBy, direction);

        Sort sort = "desc".equalsIgnoreCase(direction)
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Page<Job> jobPage = jobRepository.findAll(PageRequest.of(page, size, sort));

        List<JobDto> content = jobPage.getContent().stream()
                .map(jobMapper::toDto)
                .collect(Collectors.toList());

        return toPageResponse(jobPage, content);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<JobDto> getPublishedJobs(int page, int size, String search) {
        log.info("Fetching published jobs - page: {}, size: {}, search: {}", page, size, search);

        PageRequest pageRequest = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<Job> jobPage;

        if (search == null || search.isBlank()) {
            jobPage = jobRepository.findByStatus(JobStatus.PUBLISHED, pageRequest);
        } else {
            jobPage = jobRepository.findByStatusAndTitleContainingIgnoreCase(JobStatus.PUBLISHED, search, pageRequest);
        }

        List<JobDto> content = jobPage.getContent().stream()
                .map(jobMapper::toDto)
                .collect(Collectors.toList());

        return toPageResponse(jobPage, content);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<JobDto> getRecruiterJobs(UUID recruiterId, int page, int size) {
        log.info("Fetching jobs for recruiter: {} - page: {}, size: {}", recruiterId, page, size);

        Page<Job> jobPage = jobRepository.findByRecruiterId(recruiterId, PageRequest.of(page, size, Sort.by("createdAt").descending()));

        List<JobDto> content = jobPage.getContent().stream()
                .map(jobMapper::toDto)
                .collect(Collectors.toList());

        return toPageResponse(jobPage, content);
    }

    @Override
    public void publishJob(UUID jobId) {
        log.info("Publishing job with id: {}", jobId);

        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found with id: " + jobId));

        job.setStatus(JobStatus.PUBLISHED);
        jobRepository.save(job);

        log.info("Job published successfully with id: {}", jobId);
    }

    @Override
    public void unpublishJob(UUID jobId) {
        log.info("Unpublishing job with id: {}", jobId);

        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found with id: " + jobId));

        job.setStatus(JobStatus.DRAFT);
        jobRepository.save(job);

        log.info("Job unpublished successfully with id: {}", jobId);
    }

    @Override
    public void closeJob(UUID jobId) {
        log.info("Closing job with id: {}", jobId);

        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found with id: " + jobId));

        job.setStatus(JobStatus.CLOSED);
        jobRepository.save(job);

        log.info("Job closed successfully with id: {}", jobId);
    }

    @Override
    public void deleteJob(UUID jobId) {
        log.info("Deleting job with id: {}", jobId);

        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found with id: " + jobId));

        if (job.getStatus() != JobStatus.DRAFT && job.getStatus() != JobStatus.CLOSED) {
            throw new BadRequestException("Only jobs with DRAFT or CLOSED status can be deleted. Current status: " + job.getStatus());
        }

        jobRepository.delete(job);

        log.info("Job deleted successfully with id: {}", jobId);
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
