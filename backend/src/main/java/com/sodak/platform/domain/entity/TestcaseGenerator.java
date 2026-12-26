package com.sodak.platform.domain.entity;

import com.vladmihalcea.hibernate.type.json.JsonBinaryType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.Type;

import java.time.Instant;

@Entity
@Table(name = "testcase_generators", indexes = @Index(name = "idx_testcase_generators_problem", columnList = "problem_id"))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TestcaseGenerator {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "generator_id")
    private Long generatorId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "problem_id", nullable = false)
    private Problem problem;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "language_id")
    private Language language;

    @Column(name = "generator_type", nullable = false, length = 20)
    @Enumerated(EnumType.STRING)
    private GeneratorType generatorType;

    @Type(JsonBinaryType.class)
    @Column(name = "generator_config", nullable = false, columnDefinition = "jsonb")
    private String generatorConfig = "{}";

    @Column(name = "seed")
    private Long seed;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by", nullable = false)
    private User createdBy;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    public enum GeneratorType {
        RANDOM, CUSTOM, TEMPLATE
    }
}