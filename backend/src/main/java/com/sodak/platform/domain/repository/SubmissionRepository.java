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

    Page<Submission> findByCandidateIdAndProblemId(Long candidateId, Long problemId, Pageable pageable);

    Page<Submission> findByCandidateId(Long candidateId, Pageable pageable);

    List<Submission> findByCandidateIdAndProblemIdOrderBySubmittedAtDesc(Long candidateId, Long problemId);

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

    Optional<Submission> findByIdAndCandidateId(Long submissionId, Long candidateId);
}