package com.sodak.platform.module.problem.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SubmissionListDto {

    private Long submissionId;
    private Long problemId;
    private String problemSlug;
    private String problemTitle;
    private String languageName;
    private String status;
    private String verdict;
    private BigDecimal score;
    private Double executionTimeMs;
    private Long memoryUsedKb;
    private Instant submittedAt;
    private Instant completedAt;
}
