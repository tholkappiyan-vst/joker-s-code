package com.sodak.platform.domain.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Immutable;
import org.hibernate.annotations.Subselect;

import java.time.Instant;

@Entity
@Immutable
@Subselect("""
        SELECT
            u.user_id AS candidate_id,
            COALESCE(sp.solved_problems, 0) AS solved_problems,
            COALESCE(ts.total_submissions, 0) AS total_submissions,
            COALESCE(cr.contests_registered, 0) AS contests_registered,
            COALESCE(tc.tracks_completed, 0) AS tracks_completed
        FROM users u
        LEFT JOIN (
            SELECT candidate_id, COUNT(DISTINCT problem_id) AS solved_problems
            FROM submissions WHERE verdict = 'ACCEPTED'
            GROUP BY candidate_id
        ) sp ON sp.candidate_id = u.user_id
        LEFT JOIN (
            SELECT candidate_id, COUNT(*) AS total_submissions
            FROM submissions
            GROUP BY candidate_id
        ) ts ON ts.candidate_id = u.user_id
        LEFT JOIN (
            SELECT candidate_id, COUNT(*) AS contests_registered
            FROM contest_registrations WHERE status = 'REGISTERED'
            GROUP BY candidate_id
        ) cr ON cr.candidate_id = u.user_id
        LEFT JOIN (
            SELECT candidate_id, COUNT(*) AS tracks_completed
            FROM track_enrollments WHERE status = 'COMPLETED'
            GROUP BY candidate_id
        ) tc ON tc.candidate_id = u.user_id
        """)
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

    @Transient
    private Integer currentStreak;

    @Transient
    private Integer maxStreak;

    @Transient
    private Double acceptanceRate;

    @Transient
    private Instant lastActiveAt;
}
