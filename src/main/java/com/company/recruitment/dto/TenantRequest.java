package com.company.recruitment.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class TenantRequest {

    /** Slug — used as DB schema suffix. Must be lowercase alphanumeric + hyphens. */
    @NotBlank(message = "Tenant ID is required")
    @Pattern(regexp = "^[a-z0-9][a-z0-9-]{1,48}[a-z0-9]$",
             message = "Tenant ID must be 3-50 lowercase alphanumeric characters or hyphens")
    private String id;

    @NotBlank(message = "Tenant name is required")
    private String name;

    @Email(message = "Valid contact email is required")
    private String contactEmail;
}
