package com.sodak.platform.domain.entity;

import lombok.*;

import java.io.Serializable;
import java.util.Objects;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ContestProblemId implements Serializable {

    private Long contest;
    private Long problem;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ContestProblemId that = (ContestProblemId) o;
        return Objects.equals(contest, that.contest) && Objects.equals(problem, that.problem);
    }

    @Override
    public int hashCode() {
        return Objects.hash(contest, problem);
    }
}