package com.sodak.platform.module.problem.dto;

import com.sodak.platform.domain.entity.TestcaseGenerator;
import lombok.*;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TestcaseGeneratorDto {

    private Long generatorId;
    private Long problemId;
    private Long languageId;
    private String generatorType;
    private String generatorConfig;
    private Long seed;
    private Instant createdAt;
}