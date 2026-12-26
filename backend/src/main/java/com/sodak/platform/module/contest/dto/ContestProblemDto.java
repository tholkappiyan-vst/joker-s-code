package com.sodak.platform.module.contest.dto;

import lombok.*;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContestProblemDto {

    private Long problemId;
    private String slug;
    private String title;
    private Integer problemOrder;
    private BigDecimal points;
}