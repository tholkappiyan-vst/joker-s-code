package com.sodak.platform.module.track.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TrackAuthoringDto {
    private String slug;
    private String title;
    private String description;
    private String thumbnailUrl;
    private String difficulty;
    private Integer estimatedHours;
    private Boolean isPublic;
    private List<TrackProblemInputDto> problems;
}