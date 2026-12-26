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
    private String trackName;
    private String description;
    private String visibility;
    private List<TrackProblemInputDto> problems;
}
