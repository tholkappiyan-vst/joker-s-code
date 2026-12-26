package com.sodak.platform.module.track.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TrackProblemProgressDto {
    private String status;
    private Integer bestScore;
    private Integer attemptsCount;
    private Instant lastAttemptAt;
    private Instant completedAt;
}