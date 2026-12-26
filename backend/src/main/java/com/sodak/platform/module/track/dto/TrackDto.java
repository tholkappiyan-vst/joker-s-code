package com.sodak.platform.module.track.dto;

import com.sodak.platform.domain.entity.Track;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TrackDto {
    private Long trackId;
    private String slug;
    private String title;
    private String description;
    private String thumbnailUrl;
    private Track.TrackStatus status;
    private Track.TrackDifficulty difficulty;
    private Integer estimatedHours;
    private Boolean isPublic;
    private Instant createdAt;
    private Instant updatedAt;
    private Long authorId;
    private String authorName;
    private Integer problemCount;
    private Long enrollmentCount;
}