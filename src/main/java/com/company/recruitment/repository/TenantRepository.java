package com.company.recruitment.repository;

import com.company.recruitment.entity.Tenant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TenantRepository extends JpaRepository<Tenant, String> {

    List<Tenant> findByActiveTrue();

    boolean existsByContactEmail(String email);
}
