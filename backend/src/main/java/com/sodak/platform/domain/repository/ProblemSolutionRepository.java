package com.sodak.platform.domain.repository;

import com.sodak.platform.domain.entity.ProblemSolution;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProblemSolutionRepository extends JpaRepository<ProblemSolution, Long> {

    Optional<ProblemSolution> findByProblemIdAndLanguageId(Long problemId, Long languageId);
}