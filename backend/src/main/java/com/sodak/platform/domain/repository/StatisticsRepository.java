package com.sodak.platform.domain.repository;

import com.sodak.platform.domain.entity.Submission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StatisticsRepository extends JpaRepository<Submission, Long> {

    @Query(value = """
        SELECT p.difficulty, COUNT(DISTINCT s.problem_id) as solved_count
        FROM submissions s
        JOIN problems p ON p.problem_id = s.problem_id
        WHERE s.candidate_id = :userId AND s.verdict = 'ACCEPTED'
        GROUP BY p.difficulty
        """, nativeQuery = true)
    List<Object[]> getSolvedByDifficulty(@Param("userId") Long userId);

    @Query(value = """
        SELECT t.tag_name, COUNT(DISTINCT s.problem_id) as solved_count
        FROM submissions s
        JOIN problems p ON p.problem_id = s.problem_id
        JOIN problem_tags pt ON pt.problem_id = p.problem_id
        JOIN tags t ON t.tag_id = pt.tag_id
        WHERE s.candidate_id = :userId AND s.verdict = 'ACCEPTED'
        GROUP BY t.tag_name
        ORDER BY solved_count DESC
        LIMIT 20
        """, nativeQuery = true)
    List<Object[]> getSolvedByTag(@Param("userId") Long userId);

    @Query(value = """
        SELECT l.language_name, COUNT(*) as submission_count
        FROM submissions s
        JOIN languages l ON l.language_id = s.language_id
        WHERE s.candidate_id = :userId
        GROUP BY l.language_name
        ORDER BY submission_count DESC
        """, nativeQuery = true)
    List<Object[]> getSubmissionsByLanguage(@Param("userId") Long userId);

    @Query(value = """
        SELECT s.submission_id, p.slug, p.title, s.verdict, l.language_name, s.submitted_at
        FROM submissions s
        JOIN problems p ON p.problem_id = s.problem_id
        JOIN languages l ON l.language_id = s.language_id
        WHERE s.candidate_id = :userId
        ORDER BY s.submitted_at DESC
        LIMIT 10
        """, nativeQuery = true)
    List<Object[]> getRecentSubmissions(@Param("userId") Long userId);

    @Query(value = """
        SELECT c.contest_id, c.contest_name, cr.status, cs.total_score, cs.solved_count, cs.penalty_seconds, c.end_time,
               RANK() OVER (PARTITION BY c.contest_id ORDER BY cs.total_score DESC, cs.penalty_seconds ASC) as rank
        FROM contest_registrations cr
        JOIN contests c ON c.contest_id = cr.contest_id
        LEFT JOIN contest_standings cs ON cs.contest_id = c.contest_id AND cs.candidate_id = cr.candidate_id
        WHERE cr.candidate_id = :userId
        ORDER BY c.end_time DESC
        LIMIT 10
        """, nativeQuery = true)
    List<Object[]> getRecentContests(@Param("userId") Long userId);

    @Query(value = """
        SELECT
            COUNT(DISTINCT cr.contest_id) as total_contests,
            COUNT(DISTINCT CASE WHEN cr.status = 'REGISTERED' AND c.end_time < NOW() THEN cr.contest_id END) as contests_completed,
            COUNT(DISTINCT CASE WHEN cs.rank = 1 THEN cs.contest_id END) as contests_won,
            COUNT(DISTINCT CASE WHEN cs.rank <= 10 THEN cs.contest_id END) as contests_top10,
            AVG(cs.rank) as average_rank,
            AVG(cs.total_score) as average_score,
            MIN(cs.rank) as best_rank
        FROM contest_registrations cr
        JOIN contests c ON c.contest_id = cr.contest_id
        LEFT JOIN contest_standings cs ON cs.contest_id = cr.contest_id AND cs.candidate_id = cr.candidate_id
        WHERE cr.candidate_id = :userId
        """, nativeQuery = true)
    List<Object[]> getContestSummary(@Param("userId") Long userId);

    @Query(value = """
        SELECT COUNT(DISTINCT te.track_id) as tracks_enrolled
        FROM track_enrollments te
        WHERE te.candidate_id = :userId
        """, nativeQuery = true)
    List<Object[]> getTracksEnrolled(@Param("userId") Long userId);
}