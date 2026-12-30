package com.sodak.platform.domain.repository;

import com.sodak.platform.domain.entity.Submission;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SubmissionRepository extends JpaRepository<Submission, Long> {

    @Query(value = "SELECT s FROM Submission s JOIN FETCH s.problem JOIN FETCH s.language WHERE s.candidate.userId = :candidateId AND s.problem.problemId = :problemId",
           countQuery = "SELECT COUNT(s) FROM Submission s WHERE s.candidate.userId = :candidateId AND s.problem.problemId = :problemId")
    Page<Submission> findByCandidateIdAndProblemId(@Param("candidateId") Long candidateId, @Param("problemId") Long problemId, Pageable pageable);

    @Query(value = "SELECT s FROM Submission s JOIN FETCH s.problem JOIN FETCH s.language WHERE s.candidate.userId = :candidateId",
           countQuery = "SELECT COUNT(s) FROM Submission s WHERE s.candidate.userId = :candidateId")
    Page<Submission> findByCandidateId(@Param("candidateId") Long candidateId, Pageable pageable);

    @Query("SELECT s FROM Submission s WHERE s.candidate.userId = :candidateId AND s.problem.problemId = :problemId ORDER BY s.submittedAt DESC")
    List<Submission> findByCandidateIdAndProblemIdOrderBySubmittedAtDesc(@Param("candidateId") Long candidateId, @Param("problemId") Long problemId);

    @Query("""
            SELECT s FROM Submission s
            WHERE s.candidate.userId = :candidateId
            AND s.contest.contestId = :contestId
            ORDER BY s.submittedAt DESC
            """)
    List<Submission> findByCandidateIdAndContestId(@Param("candidateId") Long candidateId, @Param("contestId") Long contestId);

    @Query("""
            SELECT COUNT(DISTINCT s.problem.problemId) FROM Submission s
            WHERE s.candidate.userId = :candidateId
            AND s.verdict = 'ACCEPTED'
            """)
    long countDistinctSolvedProblems(@Param("candidateId") Long candidateId);

    @Query("""
            SELECT s FROM Submission s
            WHERE s.contest.contestId = :contestId
            ORDER BY s.submittedAt DESC
            """)
    List<Submission> findByContestIdOrderBySubmittedAtDesc(@Param("contestId") Long contestId);

    @Query("SELECT s FROM Submission s WHERE s.submissionId = :submissionId AND s.candidate.userId = :candidateId")
    Optional<Submission> findByIdAndCandidateId(@Param("submissionId") Long submissionId, @Param("candidateId") Long candidateId);
}
