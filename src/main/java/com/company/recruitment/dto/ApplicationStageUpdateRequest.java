package com.company.recruitment.dto;

import com.company.recruitment.enums.ApplicationStage;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApplicationStageUpdateRequest {

    @NotNull(message = "Stage is required")
    private ApplicationStage stage;

    private String notes;
}
