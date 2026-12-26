package com.sodak.platform.domain.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

@Entity
@Table(name = "testcases", indexes = @Index(name = "idx_testcases_batch", columnList = "batch_id"),
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_problem_execution_order", columnNames = {"problem_id", "execution_order"}),
                @UniqueConstraint(name = "uk_testcase_problem", columnNames = {"testcase_id", "problem_id"})
        })
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Testcase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "testcase_id")
    private Long testcaseId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "problem_id", nullable = false)
    private Problem problem;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "batch_id")
    private TestcaseGenerationBatch batch;

    @Column(name = "input_data", nullable = false, columnDefinition = "TEXT")
    private String inputData;

    @Column(name = "expected_output", nullable = false, columnDefinition = "TEXT")
    private String expectedOutput;

    @Column(name = "is_sample", nullable = false)
    private Boolean isSample = false;

    @Column(name = "is_hidden", nullable = false)
    private Boolean isHidden = true;

    @Column(name = "marks", nullable = false)
    private Integer marks = 0;

    @Column(name = "execution_order", nullable = false)
    private Integer executionOrder;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    @PreUpdate
    private void validate() {
        if (Boolean.TRUE.equals(isSample) && Boolean.TRUE.equals(isHidden)) {
            throw new IllegalStateException("A testcase cannot be both sample and hidden");
        }
    }
}