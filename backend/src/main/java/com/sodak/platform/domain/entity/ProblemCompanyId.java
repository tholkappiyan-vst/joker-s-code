package com.sodak.platform.domain.entity;

import lombok.*;

import java.io.Serializable;
import java.util.Objects;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProblemCompanyId implements Serializable {

    private Long problem;
    private Long company;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ProblemCompanyId that = (ProblemCompanyId) o;
        return Objects.equals(problem, that.problem) && Objects.equals(company, that.company);
    }

    @Override
    public int hashCode() {
        return Objects.hash(problem, company);
    }
}