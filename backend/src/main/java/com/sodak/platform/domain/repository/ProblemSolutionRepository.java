package com.sodak.platform.domain.repository;

import com.sodak.platform.domain.entity.ProblemSolution;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProblemSolutionRepository extends JpaRepository<ProblemSolution, Long> {

    @Query("SELECT ps FROM ProblemSolution ps WHERE ps.problem.problemId = :problemId AND ps.language.languageId = :languageId")
    Optional<ProblemSolution> findByProblemIdAndLanguageId(@Param("problemId") Long problemId, @Param("languageId") Long languageId);
}
