package com.sodak.platform.domain.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

@Entity
@Table(name = "submission_runs", indexes = {
        @Index(name = "idx_submission_runs_verify", columnList = "candidate_id, problem_id, language_id, source_hash, passed_all_samples"),
        @Index(name = "uk_submission_runs_composite", columnList = "run_id, candidate_id, problem_id, language_id, source_hash, passed_all_samples", unique = true)
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SubmissionRun {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "run_id")
    private Long runId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "candidate_id", nullable = false)
    private User candidate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "problem_id", nullable = false)
    private Problem problem;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "contest_id")
    private Contest contest;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "language_id", nullable = false)
    private Language language;

    @Column(name = "source_code", nullable = false, columnDefinition = "TEXT")
    private String sourceCode;

    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "source_hash", nullable = false, length = 64)
    private String sourceHash;

    @Column(name = "custom_input", columnDefinition = "TEXT")
    private String customInput;

    @Column(name = "execution_status", nullable = false, length = 20)
    @Enumerated(EnumType.STRING)
    private ExecutionStatus executionStatus = ExecutionStatus.QUEUED;

    @Column(name = "passed_all_samples", nullable = false)
    private Boolean passedAllSamples = false;

    @Column(name = "stdout", columnDefinition = "TEXT")
    private String stdout;

    @Column(name = "stderr", columnDefinition = "TEXT")
    private String stderr;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    public enum ExecutionStatus {
        QUEUED, PROCESSING, COMPLETED, FAILED
    }
}