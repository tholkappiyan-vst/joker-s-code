package com.sodak.platform.domain.entity;

import lombok.*;

import java.io.Serializable;
import java.util.Objects;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ContestStandingsId implements Serializable {

    private Long contestRegistration;
    private Long candidate;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ContestStandingsId that = (ContestStandingsId) o;
        return Objects.equals(contestRegistration, that.contestRegistration) && Objects.equals(candidate, that.candidate);
    }

    @Override
    public int hashCode() {
        return Objects.hash(contestRegistration, candidate);
    }
}