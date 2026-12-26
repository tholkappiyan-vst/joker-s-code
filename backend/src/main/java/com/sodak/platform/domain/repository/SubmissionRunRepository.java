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

    Page<SubmissionRun> findByCandidateIdAndProblemId(Long candidateId, Long problemId, Pageable pageable);

    List<SubmissionRun> findByCandidateIdAndProblemIdAndLanguageIdAndSourceHashAndPassedAllSamplesTrue(
            Long candidateId, Long problemId, Long languageId, String sourceHash);

    Optional<SubmissionRun> findByRunIdAndCandidateIdAndProblemIdAndLanguageIdAndSourceHashAndPassedAllSamplesTrue(
            Long runId, Long candidateId, Long problemId, Long languageId, String sourceHash);
}