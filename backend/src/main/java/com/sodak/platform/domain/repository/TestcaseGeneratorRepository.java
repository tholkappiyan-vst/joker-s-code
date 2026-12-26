package com.sodak.platform.domain.repository;

import com.sodak.platform.domain.entity.TestcaseGenerator;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TestcaseGeneratorRepository extends JpaRepository<TestcaseGenerator, Long> {

    @Query("SELECT tg FROM TestcaseGenerator tg WHERE tg.problem.problemId = :problemId")
    List<TestcaseGenerator> findByProblemId(@Param("problemId") Long problemId);

    @Query("SELECT tg FROM TestcaseGenerator tg WHERE tg.problem.problemId = :problemId")
    Page<TestcaseGenerator> findByProblemId(@Param("problemId") Long problemId, Pageable pageable);
}
