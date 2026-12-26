package com.sodak.platform.module.problem.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateTestcaseRequest {

    private Long batchId;

    @NotBlank
    private String inputData;

    @NotBlank
    private String expectedOutput;

    @NotNull
    private Boolean isSample;

    @NotNull
    private Boolean isHidden;

    @Builder.Default
    private Integer marks = 0;

    @NotNull
    @Positive
    private Integer executionOrder;
}