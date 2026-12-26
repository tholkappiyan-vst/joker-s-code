package com.sodak.platform.domain.repository;

import com.sodak.platform.domain.entity.SubmissionRun;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SubmissionRunRepository extends JpaRepository<SubmissionRun, Long> {

    @Query("SELECT sr FROM SubmissionRun sr WHERE sr.candidate.userId = :candidateId AND sr.problem.problemId = :problemId")
    Page<SubmissionRun> findByCandidateIdAndProblemId(@Param("candidateId") Long candidateId, @Param("problemId") Long problemId, Pageable pageable);

    @Query("SELECT sr FROM SubmissionRun sr WHERE sr.candidate.userId = :candidateId AND sr.problem.problemId = :problemId AND sr.language.languageId = :languageId AND sr.sourceHash = :sourceHash AND sr.passedAllSamples = true")
    List<SubmissionRun> findByCandidateIdAndProblemIdAndLanguageIdAndSourceHashAndPassedAllSamplesTrue(
            @Param("candidateId") Long candidateId, @Param("problemId") Long problemId, @Param("languageId") Long languageId, @Param("sourceHash") String sourceHash);

    @Query("SELECT sr FROM SubmissionRun sr WHERE sr.runId = :runId AND sr.candidate.userId = :candidateId AND sr.problem.problemId = :problemId AND sr.language.languageId = :languageId AND sr.sourceHash = :sourceHash AND sr.passedAllSamples = true")
    Optional<SubmissionRun> findByRunIdAndCandidateIdAndProblemIdAndLanguageIdAndSourceHashAndPassedAllSamplesTrue(
            @Param("runId") Long runId, @Param("candidateId") Long candidateId, @Param("problemId") Long problemId, @Param("languageId") Long languageId, @Param("sourceHash") String sourceHash);
}
