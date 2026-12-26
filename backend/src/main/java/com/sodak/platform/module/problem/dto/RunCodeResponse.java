package com.sodak.platform.module.problem.dto;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RunCodeResponse {

    private Long runId;
    private String status;
    private String stdout;
    private String stderr;
    private Double executionTimeMs;
    private Long memoryUsedKb;
    private Boolean passedAllSamples;
    private String sourceHash;
}