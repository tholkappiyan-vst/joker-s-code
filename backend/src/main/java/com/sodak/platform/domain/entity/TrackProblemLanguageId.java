package com.sodak.platform.domain.entity;

import lombok.*;

import java.io.Serializable;
import java.util.Objects;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TrackProblemLanguageId implements Serializable {

    private TrackProblemId trackProblem;
    private Long language;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        TrackProblemLanguageId that = (TrackProblemLanguageId) o;
        return Objects.equals(trackProblem, that.trackProblem)
                && Objects.equals(language, that.language);
    }

    @Override
    public int hashCode() {
        return Objects.hash(trackProblem, language);
    }
}