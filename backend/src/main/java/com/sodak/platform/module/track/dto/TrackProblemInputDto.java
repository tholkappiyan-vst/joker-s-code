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
public class TrackProblemInputDto {
    private Long problemId;
    private Integer problemOrder;
    private Integer estimatedMinutes;
    private List<String> languageSlugs;
}