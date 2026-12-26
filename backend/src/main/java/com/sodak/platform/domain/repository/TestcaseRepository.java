package com.sodak.platform.domain.repository;

import com.sodak.platform.domain.entity.Testcase;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TestcaseRepository extends JpaRepository<Testcase, Long> {

    List<Testcase> findByProblemIdOrderByExecutionOrderAsc(Long problemId);

    Page<Testcase> findByProblemId(Long problemId, Pageable pageable);

    @Query("SELECT t FROM Testcase t WHERE t.problem.problemId = :problemId AND t.isSample = true AND t.isHidden = false ORDER BY t.executionOrder")
    List<Testcase> findSampleTestcasesByProblemId(@Param("problemId") Long problemId);

    @Query("SELECT t FROM Testcase t WHERE t.problem.problemId = :problemId AND t.isHidden = true ORDER BY t.executionOrder")
    List<Testcase> findHiddenTestcasesByProblemId(@Param("problemId") Long problemId);

    Optional<Testcase> findByProblemIdAndExecutionOrder(Long problemId, Integer executionOrder);

    boolean existsByProblemIdAndExecutionOrder(Long problemId, Integer executionOrder);
}