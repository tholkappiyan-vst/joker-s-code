package com.sodak.platform.domain.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "mv_candidate_dashboard_stats")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CandidateDashboardStats {

    @Id
    @Column(name = "candidate_id")
    private Long candidateId;

    @Column(name = "solved_problems")
    private Long solvedProblems;

    @Column(name = "total_submissions")
    private Long totalSubmissions;

    @Column(name = "contests_registered")
    private Long contestsRegistered;

    @Column(name = "tracks_completed")
    private Long tracksCompleted;

    // Additional computed fields (not in MV, but can be derived)
    @Transient
    private Integer currentStreak;

    @Transient
    private Integer maxStreak;

    @Transient
    private Double acceptanceRate;

    @Transient
    private Instant lastActiveAt;
}