package com.sodak.platform.module.problem.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GenerateInputsRequest {

    @NotNull
    @Positive
    private Long generatorId;
}