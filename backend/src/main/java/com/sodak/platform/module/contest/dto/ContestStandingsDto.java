package com.sodak.platform.module.contest.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContestStandingsDto {

    private Long contestId;
    private Long candidateId;
    private String candidateName;
    private Integer rank;
    private BigDecimal totalScore;
    private Integer solvedCount;
    private Long penaltySeconds;
    private Instant lastAcceptedAt;
}