package com.sodak.platform.domain.repository;

import com.sodak.platform.domain.entity.CandidateProblemAccess;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Repository
public interface CandidateProblemAccessRepository extends JpaRepository<CandidateProblemAccess, Long> {

    Optional<CandidateProblemAccess> findByCandidateIdAndProblemId(Long candidateId, Long problemId);

    List<CandidateProblemAccess> findByCandidateId(Long candidateId);

    List<CandidateProblemAccess> findByProblemId(Long problemId);

    @Query("SELECT cpa FROM CandidateProblemAccess cpa WHERE cpa.candidate.userId = :candidateId AND cpa.problem.problemId = :problemId AND cpa.revokedAt IS NULL AND (cpa.expiresAt IS NULL OR cpa.expiresAt > :now)")
    Optional<CandidateProblemAccess> findActiveByCandidateIdAndProblemId(@Param("candidateId") Long candidateId, @Param("problemId") Long problemId, @Param("now") Instant now);

    @Modifying
    @Transactional
    @Query("UPDATE CandidateProblemAccess cpa SET cpa.revokedAt = :now WHERE cpa.candidate.userId = :candidateId AND cpa.problem.problemId = :problemId AND cpa.revokedAt IS NULL")
    void revokeAccess(@Param("candidateId") Long candidateId, @Param("problemId") Long problemId, @Param("now") Instant now);
}