package com.sodak.platform.module.problem.dto;

import com.sodak.platform.domain.entity.Testcase;
import lombok.*;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TestcaseDto {

    private Long testcaseId;
    private Long problemId;
    private Long batchId;
    private String inputData;
    private String expectedOutput;
    private Boolean isSample;
    private Boolean isHidden;
    private Integer marks;
    private Integer executionOrder;
    private Instant createdAt;
}