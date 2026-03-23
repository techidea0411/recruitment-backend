package com.company.recruitment.repository;

import com.company.recruitment.entity.Interview;
import com.company.recruitment.enums.InterviewStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface InterviewRepository extends JpaRepository<Interview, UUID> {

    List<Interview> findByApplicationId(UUID applicationId);

    Page<Interview> findByApplicationJobRecruiterId(UUID recruiterId, Pageable pageable);

    @Query("SELECT i FROM Interview i WHERE i.scheduledAt > CURRENT_TIMESTAMP AND i.status = com.company.recruitment.enums.InterviewStatus.SCHEDULED")
    List<Interview> findUpcomingInterviews();

    Page<Interview> findByInterviewerEmailAndStatus(String email, InterviewStatus status, Pageable pageable);
}
