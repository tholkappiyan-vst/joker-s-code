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
public class TrackEnrollmentDto {
    private Long enrollmentId;
    private Long trackId;
    private String trackSlug;
    private String trackTitle;
    private Long userId;
    private String userName;
    private String status; // ACTIVE, COMPLETED, DROPPED
    private Integer progressPercent;
    private Integer completedProblems;
    private Integer totalProblems;
    private Instant enrolledAt;
    private Instant completedAt;
}