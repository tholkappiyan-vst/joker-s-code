package com.sodak.platform.domain.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "track_problem_progress")
@IdClass(TrackProblemProgressId.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TrackProblemProgress {

    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "enrollment_id", nullable = false)
    private TrackEnrollment enrollment;

    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumns({
            @JoinColumn(name = "track_id", referencedColumnName = "track_id", nullable = false),
            @JoinColumn(name = "problem_id", referencedColumnName = "problem_id", nullable = false)
    })
    private TrackProblem trackProblem;

    @Column(name = "status", nullable = false, length = 20)
    @Enumerated(EnumType.STRING)
    private ProgressStatus status = ProgressStatus.NOT_STARTED;

    @Column(name = "best_score")
    private Integer bestScore;

    @Column(name = "attempts_count", nullable = false)
    private Integer attemptsCount = 0;

    @Column(name = "last_attempt_at")
    private java.time.Instant lastAttemptAt;

    @Column(name = "completed_at")
    private java.time.Instant completedAt;

    public enum ProgressStatus {
        NOT_STARTED, ATTEMPTED, COMPLETED
    }
}