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

    Optional<ContestRegistration> findByContestIdAndCandidateId(Long contestId, Long candidateId);

    List<ContestRegistration> findByCandidateId(Long candidateId);

    List<ContestRegistration> findByContestId(Long contestId);

    @Query("""
            SELECT cr FROM ContestRegistration cr
            WHERE cr.contest.contestId = :contestId
            AND cr.status = 'REGISTERED'
            """)
    List<ContestRegistration> findRegisteredByContestId(@Param("contestId") Long contestId);

    boolean existsByContestIdAndCandidateId(Long contestId, Long candidateId);
}