package com.sodak.platform.module.problem.dto;

import com.sodak.platform.domain.entity.Problem;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Set;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProblemDto {
    private Long problemId;
    private String slug;
    private String title;
    private String description;
    private String constraints;
    private Problem.Difficulty difficulty;
    private Long authorId;
    private String authorName;
    private Integer maxScore;
    private Integer timeLimitMs;
    private Integer memoryLimitMb;
    private Problem.ProblemStatus status;
    private Problem.Visibility visibility;
    private Instant createdAt;
    private Instant updatedAt;
    private Set<Long> tagIds;
    private Set<Long> languageIds;
    private Set<Long> companyIds;
    private boolean hasSolution;
    private int sampleTestcaseCount;
    private int hiddenTestcaseCount;

    private List<TagInfo> tags;
    private List<LanguageInfo> supportedLanguages;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TagInfo {
        private Long tagId;
        private String tagName;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LanguageInfo {
        private Long languageId;
        private String languageName;
    }
}