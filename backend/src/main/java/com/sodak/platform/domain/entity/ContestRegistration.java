package com.sodak.platform.domain.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

@Entity
@Table(name = "contest_registrations",
        uniqueConstraints = @UniqueConstraint(name = "uk_contest_candidate", columnNames = {"contest_id", "candidate_id"}),
        indexes = @Index(name = "idx_contest_regs_candidate", columnList = "candidate_id"))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ContestRegistration {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "registration_id")
    private Long registrationId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "contest_id", nullable = false)
    private Contest contest;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "candidate_id", nullable = false)
    private User candidate;

    @CreationTimestamp
    @Column(name = "registered_at", nullable = false, updatable = false)
    private Instant registeredAt;

    @Column(name = "status", nullable = false, length = 20)
    @Enumerated(EnumType.STRING)
    private RegistrationStatus status = RegistrationStatus.REGISTERED;

    @Column(name = "cancelled_at")
    private Instant cancelledAt;

    @Column(name = "finished_at")
    private Instant finishedAt;

    public enum RegistrationStatus {
        REGISTERED, CANCELLED
    }
}