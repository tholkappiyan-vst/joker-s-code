package com.sodak.platform.module.contest.dto;

import com.sodak.platform.domain.entity.Contest;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContestFilterRequest {

    @Builder.Default
    private int page = 0;

    @Builder.Default
    private int size = 20;

    private Contest.ContestStatus status;
}