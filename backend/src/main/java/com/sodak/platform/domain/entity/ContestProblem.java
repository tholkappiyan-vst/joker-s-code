package com.sodak.platform.domain.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "contest_problems",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_contest_problem_order", columnNames = {"contest_id", "problem_order"})
        })
@IdClass(ContestProblemId.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ContestProblem {

    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "contest_id", nullable = false)
    private Contest contest;

    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "problem_id", nullable = false)
    private Problem problem;

    @Column(name = "problem_order", nullable = false)
    private Integer problemOrder;

    @Column(name = "points", nullable = false, precision = 8, scale = 2)
    private java.math.BigDecimal points;
}