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
    private String trackName;
    private String description;
    private Track.TrackStatus status;
    private Track.Visibility visibility;
    private Instant createdAt;
    private Instant updatedAt;
    private Instant publishedAt;
    private Long authorId;
    private String authorName;
    private Integer problemCount;
    private Long enrollmentCount;
}
