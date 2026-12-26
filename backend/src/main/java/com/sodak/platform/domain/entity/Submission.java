package com.sodak.platform.domain.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "submissions", indexes = {
        @Index(name = "idx_submissions_candidate_problem", columnList = "candidate_id, problem_id, submitted_at DESC"),
        @Index(name = "idx_submissions_contest_time", columnList = "contest_id, submitted_at DESC"),
        @Index(name = "idx_submissions_candidate_verdict", columnList = "candidate_id, verdict, problem_id"),
        @Index(name = "uk_submissions_composite", columnList = "submission_id, problem_id", unique = true)
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Submission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "submission_id")
    private Long submissionId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "problem_id", nullable = false)
    private Problem problem;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "candidate_id", nullable = false)
    private User candidate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "contest_id",
            foreignKey = @ForeignKey(name = "fk_submissions_contest"))
    private Contest contest;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "language_id", nullable = false)
    private Language language;

    @Column(name = "verified_run_id")
    private Long verifiedRunId;

    @Column(name = "verified_run_passed", nullable = false)
    private Boolean verifiedRunPassed = true;

    @Column(name = "source_code", nullable = false, columnDefinition = "TEXT")
    private String sourceCode;

    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "source_hash", nullable = false, length = 64)
    private String sourceHash;

    @Column(name = "execution_status", nullable = false, length = 20)
    @Enumerated(EnumType.STRING)
    private ExecutionStatus executionStatus = ExecutionStatus.QUEUED;

    @Column(name = "verdict", length = 40)
    @Enumerated(EnumType.STRING)
    private Verdict verdict;

    @Column(name = "score", precision = 8, scale = 2)
    private BigDecimal score;

    @Column(name = "execution_time_ms")
    private Long executionTimeMs;

    @Column(name = "memory_used_kb")
    private Long memoryUsedKb;

    @Column(name = "judge0_token", length = 255)
    private String judge0Token;

    @CreationTimestamp
    @Column(name = "submitted_at", nullable = false, updatable = false)
    private Instant submittedAt;

    @UpdateTimestamp
    @Column(name = "completed_at")
    private Instant completedAt;

    public enum ExecutionStatus {
        QUEUED, PROCESSING, COMPLETED, FAILED
    }

    public enum Verdict {
        ACCEPTED, WRONG_ANSWER, TLE, MLE, RUNTIME_ERROR, COMPILATION_ERROR, INTERNAL_ERROR
    }
}