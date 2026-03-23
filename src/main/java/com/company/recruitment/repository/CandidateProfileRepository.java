package com.company.recruitment.repository;

import com.company.recruitment.entity.CandidateProfile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface CandidateProfileRepository extends JpaRepository<CandidateProfile, UUID> {

    Optional<CandidateProfile> findByUserId(UUID userId);

    @Query(value = "SELECT * FROM candidate_profiles WHERE LOWER(skills) LIKE LOWER(CONCAT('%', :skill, '%'))",
            nativeQuery = true)
    Page<CandidateProfile> searchBySkills(@Param("skill") String skill, Pageable pageable);
}
