package com.sodak.platform.module.track.dto;

import com.sodak.platform.domain.entity.Track;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TrackFilterRequest {
    private String search;
    private Track.TrackStatus status;
    private Track.TrackDifficulty difficulty;
    private Long authorId;
    private Boolean isPublic;
    private Integer page;
    private Integer size;
    private String sortBy;
    private String sortDir;
}