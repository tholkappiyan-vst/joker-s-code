package com.sodak.platform.module.contest.dto;

import com.sodak.platform.domain.entity.Contest;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Set;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContestDto {

    private Long contestId;
    private String contestName;
    private String description;
    private Long authorId;
    private String authorName;
    private Instant registrationStart;
    private Instant registrationEnd;
    private Instant startTime;
    private Instant endTime;
    private Contest.ContestStatus status;
    private Boolean isPublic;
    private Instant createdAt;
    private Instant updatedAt;
    private List<ContestProblemDto> problems;
    private Boolean registered;
    private Instant finishedAt;
}