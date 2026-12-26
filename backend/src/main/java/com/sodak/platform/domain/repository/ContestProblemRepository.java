package com.sodak.platform.domain.repository;

import com.sodak.platform.domain.entity.ContestProblem;
import com.sodak.platform.domain.entity.ContestProblemId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
public interface ContestProblemRepository extends JpaRepository<ContestProblem, ContestProblemId> {

    @Query("SELECT cp FROM ContestProblem cp WHERE cp.contest.contestId = :contestId ORDER BY cp.problemOrder ASC")
    List<ContestProblem> findByContestIdOrderByProblemOrderAsc(@Param("contestId") Long contestId);

    @Query("SELECT cp FROM ContestProblem cp WHERE cp.contest.contestId = :contestId AND cp.problem.problemId = :problemId")
    Optional<ContestProblem> findByContestIdAndProblemId(@Param("contestId") Long contestId, @Param("problemId") Long problemId);

    @Query("SELECT CASE WHEN COUNT(cp) > 0 THEN true ELSE false END FROM ContestProblem cp WHERE cp.contest.contestId = :contestId AND cp.problem.problemId = :problemId")
    boolean existsByContestIdAndProblemId(@Param("contestId") Long contestId, @Param("problemId") Long problemId);

    @Query("SELECT CASE WHEN COUNT(cp) > 0 THEN true ELSE false END FROM ContestProblem cp WHERE cp.contest.contestId = :contestId AND cp.problemOrder = :problemOrder")
    boolean existsByContestIdAndProblemOrder(@Param("contestId") Long contestId, @Param("problemOrder") Integer problemOrder);

    @Query("SELECT COUNT(cp) FROM ContestProblem cp WHERE cp.contest.contestId = :contestId")
    long countByContestId(@Param("contestId") Long contestId);

    @Modifying
    @Transactional
    @Query("DELETE FROM ContestProblem cp WHERE cp.contest.contestId = :contestId")
    void deleteByContestId(@Param("contestId") Long contestId);
}
