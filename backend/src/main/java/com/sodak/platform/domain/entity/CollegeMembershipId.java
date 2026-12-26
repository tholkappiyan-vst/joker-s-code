package com.sodak.platform.domain.entity;

import lombok.*;

import java.io.Serializable;
import java.util.Objects;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CollegeMembershipId implements Serializable {

    private Long college;
    private Long user;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CollegeMembershipId that = (CollegeMembershipId) o;
        return Objects.equals(college, that.college) && Objects.equals(user, that.user);
    }

    @Override
    public int hashCode() {
        return Objects.hash(college, user);
    }
}