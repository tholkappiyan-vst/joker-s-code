package com.sodak.platform.domain.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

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
    @Column(name = "problem_id", nullable = false)
    private Long problemId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumns({
            @JoinColumn(name = "track_id", referencedColumnName = "track_id", insertable = false, updatable = false),
            @JoinColumn(name = "problem_id", referencedColumnName = "problem_id", insertable = false, updatable = false)
    })
    private TrackProblem trackProblem;

    @Column(name = "track_id", nullable = false)
    private Long trackId;

    @Column(name = "status", nullable = false, length = 20)
    @Enumerated(EnumType.STRING)
    private ProgressStatus status = ProgressStatus.NOT_STARTED;

    @Column(name = "solved_at")
    private Instant solvedAt;

    @Column(name = "best_submission_id")
    private Long bestSubmissionId;

    public enum ProgressStatus {
        NOT_STARTED, ATTEMPTED, SOLVED
    }
}
