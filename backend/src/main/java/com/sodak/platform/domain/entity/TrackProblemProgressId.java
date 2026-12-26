package com.sodak.platform.domain.entity;

import lombok.*;

import java.io.Serializable;
import java.util.Objects;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TrackProblemProgressId implements Serializable {

    private Long enrollment;
    private Long problemId;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        TrackProblemProgressId that = (TrackProblemProgressId) o;
        return Objects.equals(enrollment, that.enrollment)
                && Objects.equals(problemId, that.problemId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(enrollment, problemId);
    }
}
