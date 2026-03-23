package com.company.recruitment.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserDto {

    private UUID id;

    private String firstName;

    private String lastName;

    private String email;

    private String phone;

    private boolean active;

    private boolean emailVerified;

    private Set<String> roles;

    private LocalDateTime createdAt;
}
