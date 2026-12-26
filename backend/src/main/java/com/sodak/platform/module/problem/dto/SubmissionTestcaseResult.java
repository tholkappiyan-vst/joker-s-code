package com.sodak.platform.module.problem.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SubmissionTestcaseResult {
    private Long testcaseId;
    private Integer testcaseOrder;
    private String verdict;
    private Integer timeMs;
    private Integer memoryKb;
    private String errorMessage;
    private String output;
    private String expectedOutput;
}