package com.sodak.platform.module.problem.service;

import com.sodak.platform.common.dto.ApiResponse;
import com.sodak.platform.common.dto.PageResponse;
import com.sodak.platform.common.exception.BusinessException;
import com.sodak.platform.domain.entity.Language;
import com.sodak.platform.domain.entity.Problem;
import com.sodak.platform.domain.entity.Submission;
import com.sodak.platform.domain.entity.SubmissionRun;
import com.sodak.platform.domain.entity.Testcase;
import com.sodak.platform.domain.entity.User;
import com.sodak.platform.domain.repository.LanguageRepository;
import com.sodak.platform.domain.repository.ProblemRepository;
import com.sodak.platform.domain.repository.SubmissionRepository;
import com.sodak.platform.domain.repository.SubmissionRunRepository;
import com.sodak.platform.domain.repository.TestcaseRepository;
import com.sodak.platform.module.problem.dto.SubmissionListDto;
import com.sodak.platform.module.problem.dto.SubmitCodeRequest;
import com.sodak.platform.module.problem.dto.SubmitCodeResponse;
import com.sodak.platform.module.problem.dto.SubmissionTestcaseResult;
import com.sodak.platform.security.JwtUserDetails;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class SubmissionService {

    private final ProblemRepository problemRepository;
    private final LanguageRepository languageRepository;
    private final SubmissionRunRepository submissionRunRepository;
    private final SubmissionRepository submissionRepository;
    private final TestcaseRepository testcaseRepository;
    private final Judge0Service judge0Service;

    @Transactional
    public ApiResponse<SubmitCodeResponse> submitCode(String slug, SubmitCodeRequest request, JwtUserDetails currentUser) {
        Problem problem = problemRepository.findBySlug(slug)
                .orElseThrow(() -> new BusinessException("PROBLEM_NOT_FOUND", "Problem not found"));

        if (!canAccessProblem(problem, currentUser)) {
            throw new BusinessException("ACCESS_DENIED", "You don't have access to this problem");
        }

        Language language = languageRepository.findById(request.getLanguageId())
                .orElseThrow(() -> new BusinessException("LANGUAGE_NOT_FOUND", "Language not found"));

        // Verify the run exists and matches
        SubmissionRun run = submissionRunRepository.findByRunIdAndCandidateIdAndProblemIdAndLanguageIdAndSourceHashAndPassedAllSamplesTrue(
                request.getVerifiedRunId(),
                currentUser.getUserId(),
                problem.getProblemId(),
                language.getLanguageId(),
                computeSourceHash(request.getSourceCode())
        ).orElseThrow(() -> new BusinessException("INVALID_VERIFIED_RUN", "Verified run not found or does not match"));

        if (!run.getPassedAllSamples()) {
            throw new BusinessException("RUN_NOT_PASSED", "Verified run did not pass all sample testcases");
        }

        // Create submission
        Submission submission = Submission.builder()
                .problem(problem)
                .candidate(currentUser.getUser())
                .language(language)
                .verifiedRunId(run.getRunId())
                .verifiedRunPassed(true)
                .sourceCode(request.getSourceCode())
                .sourceHash(computeSourceHash(request.getSourceCode()))
                .executionStatus(Submission.ExecutionStatus.QUEUED)
                .build();

        submission = submissionRepository.save(submission);

        // Execute against all testcases (sample + hidden)
        try {
            submission.setExecutionStatus(Submission.ExecutionStatus.PROCESSING);
            submissionRepository.save(submission);

            List<Testcase> allTestcases = testcaseRepository.findByProblemIdOrderByExecutionOrderAsc(problem.getProblemId());

            Judge0Service.ExecutionResult result = judge0Service.executeCode(
                    request.getSourceCode(),
                    language.getJudge0LanguageId(),
                    null, // No custom input for submission
                    problem.getTimeLimitMs(),
                    problem.getMemoryLimitMb()
            );

            // Process results against all testcases
            Submission.ExecutionStatus executionStatus = Submission.ExecutionStatus.COMPLETED;
            Submission.Verdict verdict = Submission.Verdict.ACCEPTED;
            Double maxTime = 0.0;
            Long maxMemory = 0L;

            for (Testcase testcase : allTestcases) {
                // This is simplified - in reality you'd run each testcase separately
                // or use Judge0's batch execution
                boolean passed = verifyOutput(result.getStdout(), testcase.getExpectedOutput());

                if (!passed) {
                    verdict = Submission.Verdict.WRONG_ANSWER;
                    executionStatus = Submission.ExecutionStatus.COMPLETED;
                    break;
                }

                if (result.getTime() != null) maxTime = Math.max(maxTime, result.getTime());
                if (result.getMemory() != null) maxMemory = Math.max(maxMemory, result.getMemory());
            }

            submission.setExecutionStatus(executionStatus);
            submission.setVerdict(verdict);
            submission.setScore(verdict == Submission.Verdict.ACCEPTED ? BigDecimal.valueOf(problem.getMaxScore()) : BigDecimal.ZERO);
            submission.setExecutionTimeMs(maxTime > 0 ? maxTime.longValue() : null);
            submission.setMemoryUsedKb(maxMemory);
            submission.setCompletedAt(Instant.now());
            submission.setJudge0Token(""); // Would store actual token from Judge0

            submission = submissionRepository.save(submission);

            SubmitCodeResponse response = SubmitCodeResponse.builder()
                    .submissionId(submission.getSubmissionId())
                    .status(submission.getExecutionStatus().name())
                    .verdict(submission.getVerdict() != null ? submission.getVerdict().name() : null)
                    .score(submission.getScore())
                    .executionTimeMs(submission.getExecutionTimeMs() != null ? submission.getExecutionTimeMs().doubleValue() : null)
                    .memoryUsedKb(submission.getMemoryUsedKb())
                    .submittedAt(submission.getSubmittedAt())
                    .completedAt(submission.getCompletedAt())
                    .build();

            return ApiResponse.success(response);

        } catch (Exception e) {
            log.error("Submission execution failed", e);
            submission.setExecutionStatus(Submission.ExecutionStatus.FAILED);
            submission.setVerdict(Submission.Verdict.INTERNAL_ERROR);
            submissionRepository.save(submission);
            throw new BusinessException("SUBMISSION_FAILED", "Submission failed: " + e.getMessage());
        }
    }

    @Transactional(readOnly = true)
    public ApiResponse<PageResponse<SubmissionListDto>> getUserSubmissions(JwtUserDetails currentUser, int page, int size) {
        Pageable pageable = PageRequest.of(page, Math.min(size, 100), Sort.by(Sort.Direction.DESC, "submittedAt"));
        Page<Submission> submissions = submissionRepository.findByCandidateId(currentUser.getUserId(), pageable);
        Page<SubmissionListDto> dtoPage = submissions.map(this::toListDto);
        return ApiResponse.success(PageResponse.of(dtoPage));
    }

    @Transactional(readOnly = true)
    public ApiResponse<PageResponse<SubmissionListDto>> getSubmissionsByProblem(String slug, JwtUserDetails currentUser, int page, int size) {
        Problem problem = problemRepository.findBySlug(slug)
                .orElseThrow(() -> new BusinessException("PROBLEM_NOT_FOUND", "Problem not found"));

        Pageable pageable = PageRequest.of(page, Math.min(size, 100), Sort.by(Sort.Direction.DESC, "submittedAt"));
        Page<Submission> submissions = submissionRepository.findByCandidateIdAndProblemId(
                currentUser.getUserId(), problem.getProblemId(), pageable);
        Page<SubmissionListDto> dtoPage = submissions.map(this::toListDto);
        return ApiResponse.success(PageResponse.of(dtoPage));
    }

    private SubmissionListDto toListDto(Submission s) {
        return SubmissionListDto.builder()
                .submissionId(s.getSubmissionId())
                .problemId(s.getProblem().getProblemId())
                .problemSlug(s.getProblem().getSlug())
                .problemTitle(s.getProblem().getTitle())
                .languageName(s.getLanguage().getLanguageName())
                .status(s.getExecutionStatus().name())
                .verdict(s.getVerdict() != null ? s.getVerdict().name() : null)
                .score(s.getScore())
                .executionTimeMs(s.getExecutionTimeMs() != null ? s.getExecutionTimeMs().doubleValue() : null)
                .memoryUsedKb(s.getMemoryUsedKb())
                .submittedAt(s.getSubmittedAt())
                .completedAt(s.getCompletedAt())
                .build();
    }

    public boolean verifyOutput(String actualOutput, String expectedOutput) {
        if (actualOutput == null || expectedOutput == null) return false;
        return actualOutput.trim().equals(expectedOutput.trim());
    }

    private String computeSourceHash(String sourceCode) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(sourceCode.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (Exception e) {
            throw new RuntimeException("Failed to compute source hash", e);
        }
    }

    private boolean canAccessProblem(Problem problem, JwtUserDetails currentUser) {
        if (currentUser.hasRole("ADMIN") || currentUser.hasRole("SUPERADMIN")) {
            return true;
        }
        if (problem.getAuthor().getUserId().equals(currentUser.getUserId())) {
            return true;
        }
        if (problem.getStatus() != Problem.ProblemStatus.PUBLISHED) {
            return false;
        }
        if (problem.getVisibility() == Problem.Visibility.PUBLIC) {
            return true;
        }
        return problem.getVisibility() == Problem.Visibility.RESTRICTED;
    }
}