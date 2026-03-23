package com.company.recruitment.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class TenantDto {
    private String id;
    private String name;
    private String contactEmail;
    private String dbSchema;
    private boolean active;
    private boolean provisioned;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
