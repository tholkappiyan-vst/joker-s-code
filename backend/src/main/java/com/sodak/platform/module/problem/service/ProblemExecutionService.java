package com.sodak.platform.module.problem.service;

import com.sodak.platform.common.dto.ApiResponse;
import com.sodak.platform.common.exception.BusinessException;
import com.sodak.platform.domain.entity.Language;
import com.sodak.platform.domain.entity.Problem;
import com.sodak.platform.domain.entity.SubmissionRun;
import com.sodak.platform.domain.entity.Testcase;
import com.sodak.platform.domain.entity.User;
import com.sodak.platform.domain.repository.LanguageRepository;
import com.sodak.platform.domain.repository.ProblemRepository;
import com.sodak.platform.domain.repository.SubmissionRunRepository;
import com.sodak.platform.domain.repository.TestcaseRepository;
import com.sodak.platform.module.problem.dto.RunCodeRequest;
import com.sodak.platform.module.problem.dto.RunCodeResponse;
import com.sodak.platform.module.problem.dto.SubmissionTestcaseResult;
import com.sodak.platform.security.JwtUserDetails;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProblemExecutionService {

    private final ProblemRepository problemRepository;
    private final LanguageRepository languageRepository;
    private final TestcaseRepository testcaseRepository;
    private final SubmissionRunRepository submissionRunRepository;
    private final Judge0Service judge0Service;

    @Transactional
    public ApiResponse<RunCodeResponse> runCode(String slug, RunCodeRequest request, JwtUserDetails currentUser) {
        Problem problem = problemRepository.findBySlug(slug)
                .orElseThrow(() -> new BusinessException("PROBLEM_NOT_FOUND", "Problem not found"));

        if (!canAccessProblem(problem, currentUser)) {
            throw new BusinessException("ACCESS_DENIED", "You don't have access to this problem");
        }

        Language language = languageRepository.findById(request.getLanguageId())
                .orElseThrow(() -> new BusinessException("LANGUAGE_NOT_FOUND", "Language not found"));

        if (!language.getIsActive()) {
            throw new BusinessException("LANGUAGE_DISABLED", "This language is not available");
        }

        // Check if language is allowed for this problem
        boolean languageAllowed = problem.getLanguages().stream()
                .anyMatch(l -> l.getLanguageId().equals(language.getLanguageId()));
        if (!languageAllowed) {
            throw new BusinessException("LANGUAGE_NOT_ALLOWED", "This language is not allowed for this problem");
        }

        String sourceHash = computeSourceHash(request.getSourceCode());

        // Create submission run record
        SubmissionRun run = SubmissionRun.builder()
                .candidate(currentUser.getUser())
                .problem(problem)
                .language(language)
                .sourceCode(request.getSourceCode())
                .sourceHash(sourceHash)
                .customInput(request.getCustomInput())
                .executionStatus(SubmissionRun.ExecutionStatus.QUEUED)
                .build();

        run = submissionRunRepository.save(run);

        // Execute via Judge0
        try {
            run.setExecutionStatus(SubmissionRun.ExecutionStatus.PROCESSING);
            submissionRunRepository.save(run);

            Judge0Service.ExecutionResult result = judge0Service.executeCode(
                    request.getSourceCode(),
                    language.getJudge0LanguageId(),
                    request.getCustomInput(),
                    problem.getTimeLimitMs(),
                    problem.getMemoryLimitMb()
            );

            run.setExecutionStatus(SubmissionRun.ExecutionStatus.COMPLETED);
            run.setStdout(result.getStdout());
            run.setStderr(result.getStderr());

            // Check against sample testcases if no custom input
            boolean passedAllSamples = true;
            if (request.getCustomInput() == null || request.getCustomInput().isBlank()) {
                List<Testcase> sampleTestcases = testcaseRepository.findSampleTestcasesByProblemId(problem.getProblemId());
                passedAllSamples = judge0Service.verifyAgainstTestcases(result, sampleTestcases);
            }
            run.setPassedAllSamples(passedAllSamples);

            run = submissionRunRepository.save(run);

            RunCodeResponse response = RunCodeResponse.builder()
                    .runId(run.getRunId())
                    .status(result.getStatus())
                    .stdout(result.getStdout())
                    .stderr(result.getStderr())
                    .executionTimeMs(result.getTime())
                    .memoryUsedKb(result.getMemory())
                    .passedAllSamples(passedAllSamples)
                    .sourceHash(sourceHash)
                    .build();

            return ApiResponse.success(response);

        } catch (Exception e) {
            log.error("Code execution failed", e);
            run.setExecutionStatus(SubmissionRun.ExecutionStatus.FAILED);
            run.setStderr(e.getMessage());
            submissionRunRepository.save(run);
            throw new BusinessException("EXECUTION_FAILED", "Code execution failed: " + e.getMessage());
        }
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
        // TODO: Check candidate_problem_access grant
        return problem.getVisibility() == Problem.Visibility.RESTRICTED;
    }
}