package com.sodak.platform.domain.entity;

import lombok.*;

import java.io.Serializable;
import java.util.Objects;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TrackProblemId implements Serializable {

    private Long track;
    private Long problem;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        TrackProblemId that = (TrackProblemId) o;
        return Objects.equals(track, that.track) && Objects.equals(problem, that.problem);
    }

    @Override
    public int hashCode() {
        return Objects.hash(track, problem);
    }
}