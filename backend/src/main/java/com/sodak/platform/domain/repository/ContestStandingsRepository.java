package com.sodak.platform.domain.repository;

import com.sodak.platform.domain.entity.ContestStandings;
import com.sodak.platform.domain.entity.ContestStandingsId;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ContestStandingsRepository extends JpaRepository<ContestStandings, ContestStandingsId> {

    @Query("SELECT cs FROM ContestStandings cs WHERE cs.contest.contestId = :contestId AND cs.candidate.userId = :candidateId")
    Optional<ContestStandings> findByContestIdAndCandidateId(@Param("contestId") Long contestId, @Param("candidateId") Long candidateId);

    @Query("SELECT cs FROM ContestStandings cs WHERE cs.contest.contestId = :contestId ORDER BY cs.totalScore DESC, cs.penaltySeconds ASC, cs.lastAcceptedAt ASC")
    Page<ContestStandings> findByContestIdOrderByTotalScoreDescPenaltySecondsAscLastAcceptedAtAsc(
            @Param("contestId") Long contestId, Pageable pageable);

    @Query("SELECT cs FROM ContestStandings cs WHERE cs.candidate.userId = :candidateId")
    List<ContestStandings> findByCandidateId(@Param("candidateId") Long candidateId);

    @Query("SELECT cs FROM ContestStandings cs WHERE cs.contest.contestId = :contestId ORDER BY cs.totalScore DESC, cs.penaltySeconds ASC, cs.lastAcceptedAt ASC")
    List<ContestStandings> findByContestIdOrderByRank(@Param("contestId") Long contestId);
}
