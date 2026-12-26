package com.sodak.platform.domain.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "contest_standings",
        indexes = {
                @Index(name = "idx_contest_standings_rank", columnList = "contest_id, total_score DESC, penalty_seconds ASC, last_accepted_at ASC"),
                @Index(name = "idx_contest_standings_candidate", columnList = "candidate_id")
        })
@IdClass(ContestStandingsId.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ContestStandings {

    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "contest_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_standings_registration_contest"))
    private ContestRegistration contestRegistration;

    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "candidate_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_standings_registration_candidate"))
    private User candidate;

    @Column(name = "total_score", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalScore = BigDecimal.ZERO;

    @Column(name = "solved_count", nullable = false)
    private Integer solvedCount = 0;

    @Column(name = "penalty_seconds", nullable = false)
    private Long penaltySeconds = 0L;

    @Column(name = "last_accepted_at")
    private Instant lastAcceptedAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
}