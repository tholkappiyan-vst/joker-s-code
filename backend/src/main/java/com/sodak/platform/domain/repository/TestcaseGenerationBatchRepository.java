package com.sodak.platform.domain.repository;

import com.sodak.platform.domain.entity.TestcaseGenerationBatch;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TestcaseGenerationBatchRepository extends JpaRepository<TestcaseGenerationBatch, Long> {

    List<TestcaseGenerationBatch> findByProblemIdOrderByCreatedAtDesc(Long problemId);

    Page<TestcaseGenerationBatch> findByProblemId(Long problemId, Pageable pageable);
}