package com.company.recruitment.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * Tenant registry — lives in the master 'recruitment' schema.
 * The explicit schema="recruitment" ensures JPA always queries the master
 * even when a tenant datasource is active on the connection.
 */
@Entity
@Table(name = "tenants", schema = "recruitment")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Tenant {

    /** Human-readable slug, e.g. "acme". Used as the DB schema suffix: tenant_acme */
    @Id
    @Column(name = "id", length = 50)
    private String id;

    @Column(name = "name", nullable = false, length = 200)
    private String name;

    @Column(name = "contact_email", length = 255)
    private String contactEmail;

    @Column(name = "db_schema", nullable = false, length = 100)
    private String dbSchema;

    @Column(name = "active", nullable = false)
    @Builder.Default
    private boolean active = true;

    @Column(name = "provisioned", nullable = false)
    @Builder.Default
    private boolean provisioned = false;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
