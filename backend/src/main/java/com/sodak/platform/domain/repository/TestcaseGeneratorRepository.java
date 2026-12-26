package com.sodak.platform.domain.repository;

import com.sodak.platform.domain.entity.TestcaseGenerator;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TestcaseGeneratorRepository extends JpaRepository<TestcaseGenerator, Long> {

    List<TestcaseGenerator> findByProblemId(Long problemId);

    Page<TestcaseGenerator> findByProblemId(Long problemId, Pageable pageable);
}