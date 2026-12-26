package com.sodak.platform.module.problem.dto;

import com.sodak.platform.domain.entity.Submission;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SubmitCodeResponse {

    private Long submissionId;
    private String status;
    private String verdict;
    private BigDecimal score;
    private Double executionTimeMs;
    private Long memoryUsedKb;
    private Instant submittedAt;
    private Instant completedAt;
}