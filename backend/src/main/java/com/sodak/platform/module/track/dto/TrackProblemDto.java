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
public class TrackProblemDto {
    private Long problemId;
    private String slug;
    private String title;
    private String difficulty;
    private Integer problemOrder;
    private Integer estimatedMinutes;
    private List<String> tagNames;
    private List<String> languageSlugs;
    private TrackProblemProgressDto progress;
}