package com.company.recruitment.repository;

import com.company.recruitment.entity.Application;
import com.company.recruitment.enums.ApplicationStage;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ApplicationRepository extends JpaRepository<Application, UUID> {

    Page<Application> findByJobId(UUID jobId, Pageable pageable);

    Page<Application> findByCandidateId(UUID candidateId, Pageable pageable);

    Optional<Application> findByJobIdAndCandidateId(UUID jobId, UUID candidateId);

    boolean existsByJobIdAndCandidateId(UUID jobId, UUID candidateId);

    long countByStage(ApplicationStage stage);

    @Query("SELECT a.stage, COUNT(a) FROM Application a WHERE a.job.recruiter.id = :recruiterId GROUP BY a.stage")
    List<Object[]> countByStageForRecruiter(@Param("recruiterId") UUID recruiterId);

    long countByJobRecruiterId(UUID recruiterId);

    Page<Application> findByJobRecruiterIdAndStage(UUID recruiterId, ApplicationStage stage, Pageable pageable);

    Page<Application> findByJobRecruiterId(UUID recruiterId, Pageable pageable);

    @Query(value = "SELECT AVG(EXTRACT(EPOCH FROM (updated_at - created_at)) / 86400.0) FROM applications WHERE stage = 'HIRED'",
            nativeQuery = true)
    Double averageTimeToHire();

    List<Application> findByStage(ApplicationStage stage);
}
