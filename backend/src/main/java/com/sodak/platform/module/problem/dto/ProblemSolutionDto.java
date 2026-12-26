package com.sodak.platform.module.problem.dto;

import com.sodak.platform.domain.entity.ProblemSolution;
import lombok.*;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProblemSolutionDto {

    private Long solutionId;
    private Long problemId;
    private Long languageId;
    private String sourceCode;
    private Instant createdAt;
    private Instant updatedAt;
}