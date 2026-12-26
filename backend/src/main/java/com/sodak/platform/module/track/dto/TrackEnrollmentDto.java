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
    private String trackName;
    private Long userId;
    private String userName;
    private String status;
    private Integer totalProblems;
    private Instant enrolledAt;
    private Instant completedAt;
}
