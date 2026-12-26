package com.sodak.platform.domain.repository;

import com.sodak.platform.domain.entity.ContestProblem;
import com.sodak.platform.domain.entity.ContestProblemId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ContestProblemRepository extends JpaRepository<ContestProblem, ContestProblemId> {

    List<ContestProblem> findByContestIdOrderByProblemOrderAsc(Long contestId);

    Optional<ContestProblem> findByContestIdAndProblemId(Long contestId, Long problemId);

    boolean existsByContestIdAndProblemId(Long contestId, Long problemId);

    boolean existsByContestIdAndProblemOrder(Long contestId, Integer problemOrder);

    long countByContestId(Long contestId);

    void deleteByContestId(Long contestId);
}