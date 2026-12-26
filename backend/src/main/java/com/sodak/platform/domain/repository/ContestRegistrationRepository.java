package com.sodak.platform.domain.repository;

import com.sodak.platform.domain.entity.ContestRegistration;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ContestRegistrationRepository extends JpaRepository<ContestRegistration, Long> {

    @Query("SELECT cr FROM ContestRegistration cr WHERE cr.contest.contestId = :contestId AND cr.candidate.userId = :candidateId")
    Optional<ContestRegistration> findByContestIdAndCandidateId(@Param("contestId") Long contestId, @Param("candidateId") Long candidateId);

    @Query("SELECT cr FROM ContestRegistration cr WHERE cr.candidate.userId = :candidateId")
    List<ContestRegistration> findByCandidateId(@Param("candidateId") Long candidateId);

    @Query("SELECT cr FROM ContestRegistration cr WHERE cr.contest.contestId = :contestId")
    List<ContestRegistration> findByContestId(@Param("contestId") Long contestId);

    @Query("""
            SELECT cr FROM ContestRegistration cr
            WHERE cr.contest.contestId = :contestId
            AND cr.status = 'REGISTERED'
            """)
    List<ContestRegistration> findRegisteredByContestId(@Param("contestId") Long contestId);

    @Query("SELECT CASE WHEN COUNT(cr) > 0 THEN true ELSE false END FROM ContestRegistration cr WHERE cr.contest.contestId = :contestId AND cr.candidate.userId = :candidateId")
    boolean existsByContestIdAndCandidateId(@Param("contestId") Long contestId, @Param("candidateId") Long candidateId);
}
