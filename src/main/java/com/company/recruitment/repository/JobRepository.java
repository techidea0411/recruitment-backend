package com.company.recruitment.repository;

import com.company.recruitment.entity.Job;
import com.company.recruitment.enums.JobStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface JobRepository extends JpaRepository<Job, UUID> {

    Page<Job> findByStatus(JobStatus status, Pageable pageable);

    Page<Job> findByRecruiterId(UUID recruiterId, Pageable pageable);

    @Query(value = "SELECT * FROM jobs WHERE LOWER(title) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "OR LOWER(department) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "OR LOWER(location) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "OR LOWER(required_skills) LIKE LOWER(CONCAT('%', :keyword, '%'))",
            nativeQuery = true)
    Page<Job> searchJobs(@Param("keyword") String keyword, Pageable pageable);

    long countByStatus(JobStatus status);

    Page<Job> findByStatusAndTitleContainingIgnoreCase(JobStatus status, String title, Pageable pageable);
}
