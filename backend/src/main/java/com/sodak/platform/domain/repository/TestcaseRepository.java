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

    @Query("SELECT t FROM Testcase t WHERE t.problem.problemId = :problemId ORDER BY t.executionOrder ASC")
    List<Testcase> findByProblemIdOrderByExecutionOrderAsc(@Param("problemId") Long problemId);

    @Query("SELECT t FROM Testcase t WHERE t.problem.problemId = :problemId")
    Page<Testcase> findByProblemId(@Param("problemId") Long problemId, Pageable pageable);

    @Query("SELECT t FROM Testcase t WHERE t.problem.problemId = :problemId AND t.isSample = true AND t.isHidden = false ORDER BY t.executionOrder")
    List<Testcase> findSampleTestcasesByProblemId(@Param("problemId") Long problemId);

    @Query("SELECT t FROM Testcase t WHERE t.problem.problemId = :problemId AND t.isHidden = true ORDER BY t.executionOrder")
    List<Testcase> findHiddenTestcasesByProblemId(@Param("problemId") Long problemId);

    @Query("SELECT t FROM Testcase t WHERE t.problem.problemId = :problemId AND t.executionOrder = :executionOrder")
    Optional<Testcase> findByProblemIdAndExecutionOrder(@Param("problemId") Long problemId, @Param("executionOrder") Integer executionOrder);

    @Query("SELECT CASE WHEN COUNT(t) > 0 THEN true ELSE false END FROM Testcase t WHERE t.problem.problemId = :problemId AND t.executionOrder = :executionOrder")
    boolean existsByProblemIdAndExecutionOrder(@Param("problemId") Long problemId, @Param("executionOrder") Integer executionOrder);
}
