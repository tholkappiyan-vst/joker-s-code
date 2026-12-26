package com.sodak.platform.domain.repository;

import com.sodak.platform.domain.entity.TestcaseGenerationBatch;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TestcaseGenerationBatchRepository extends JpaRepository<TestcaseGenerationBatch, Long> {

    @Query("SELECT tgb FROM TestcaseGenerationBatch tgb WHERE tgb.problem.problemId = :problemId ORDER BY tgb.createdAt DESC")
    List<TestcaseGenerationBatch> findByProblemIdOrderByCreatedAtDesc(@Param("problemId") Long problemId);

    @Query("SELECT tgb FROM TestcaseGenerationBatch tgb WHERE tgb.problem.problemId = :problemId")
    Page<TestcaseGenerationBatch> findByProblemId(@Param("problemId") Long problemId, Pageable pageable);
}
