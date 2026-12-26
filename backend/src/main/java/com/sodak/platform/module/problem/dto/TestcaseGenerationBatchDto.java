package com.sodak.platform.module.problem.dto;

import com.sodak.platform.domain.entity.TestcaseGenerationBatch;
import lombok.*;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TestcaseGenerationBatchDto {

    private Long batchId;
    private Long problemId;
    private Long generatorId;
    private Long solutionId;
    private Integer generatedCount;
    private String status;
    private Instant createdAt;
}