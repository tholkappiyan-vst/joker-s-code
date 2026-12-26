package com.sodak.platform.module.problem.dto;

import com.sodak.platform.domain.entity.Problem;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProblemFilterRequest {
    @Builder.Default
    private int page = 0;

    @Builder.Default
    private int size = 20;

    private Problem.Difficulty difficulty;
    private Long tagId;
    private String search;
}