package com.sodak.platform.module.problem.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RunCodeRequest {

    @NotNull
    @Positive
    private Long languageId;

    @NotBlank
    private String sourceCode;

    private String customInput;
}