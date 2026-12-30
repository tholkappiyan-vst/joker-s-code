package com.sodak.platform.module.problem.controller;

import com.sodak.platform.common.dto.ApiResponse;
import com.sodak.platform.common.dto.PageResponse;
import com.sodak.platform.module.problem.dto.*;
import com.sodak.platform.module.problem.service.ProblemAuthoringService;
import com.sodak.platform.module.problem.service.ProblemExecutionService;
import com.sodak.platform.module.problem.service.ProblemService;
import com.sodak.platform.module.problem.service.SubmissionService;
import com.sodak.platform.security.JwtUserDetails;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/problems")
@RequiredArgsConstructor
public class ProblemController {

    private final ProblemService problemService;
    private final ProblemExecutionService problemExecutionService;
    private final SubmissionService submissionService;
    private final ProblemAuthoringService problemAuthoringService;

    // Public/Candidate endpoints
    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<ProblemDto>>> getProblems(
            @Valid ProblemFilterRequest filter,
            @AuthenticationPrincipal JwtUserDetails currentUser) {
        return ResponseEntity.ok(problemService.getProblems(filter, currentUser));
    }

    @GetMapping("/{slug}")
    public ResponseEntity<ApiResponse<ProblemDto>> getProblem(
            @PathVariable String slug,
            @AuthenticationPrincipal JwtUserDetails currentUser) {
        return ResponseEntity.ok(problemService.getProblemBySlug(slug, currentUser));
    }

    @PostMapping("/{slug}/run")
    public ResponseEntity<ApiResponse<RunCodeResponse>> runCode(
            @PathVariable String slug,
            @Valid @RequestBody RunCodeRequest request,
            @AuthenticationPrincipal JwtUserDetails currentUser) {
        return ResponseEntity.ok(problemExecutionService.runCode(slug, request, currentUser));
    }

    @PostMapping("/{slug}/submissions")
    public ResponseEntity<ApiResponse<SubmitCodeResponse>> submitCode(
            @PathVariable String slug,
            @Valid @RequestBody SubmitCodeRequest request,
            @AuthenticationPrincipal JwtUserDetails currentUser) {
        return ResponseEntity.ok(submissionService.submitCode(slug, request, currentUser));
    }

    @GetMapping("/{slug}/submissions")
    public ResponseEntity<ApiResponse<PageResponse<SubmissionListDto>>> getSubmissions(
            @PathVariable String slug,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @AuthenticationPrincipal JwtUserDetails currentUser) {
        return ResponseEntity.ok(submissionService.getSubmissionsByProblem(slug, currentUser, page, size));
    }

    // Author endpoints (require AUTHOR role)
    @PostMapping
    public ResponseEntity<ApiResponse<ProblemDto>> createProblem(
            @Valid @RequestBody ProblemDto request,
            @AuthenticationPrincipal JwtUserDetails currentUser) {
        return ResponseEntity.ok(problemService.createProblem(request, currentUser));
    }

    @PutMapping("/{problemId}")
    public ResponseEntity<ApiResponse<ProblemDto>> updateProblem(
            @PathVariable Long problemId,
            @Valid @RequestBody ProblemDto request,
            @AuthenticationPrincipal JwtUserDetails currentUser) {
        return ResponseEntity.ok(problemService.updateProblem(problemId, request, currentUser));
    }

    @PostMapping("/{problemId}/publish")
    public ResponseEntity<ApiResponse<Void>> publishProblem(
            @PathVariable Long problemId,
            @AuthenticationPrincipal JwtUserDetails currentUser) {
        return ResponseEntity.ok(problemService.publishProblem(problemId, currentUser));
    }

    @DeleteMapping("/{problemId}")
    public ResponseEntity<ApiResponse<Void>> deleteProblem(
            @PathVariable Long problemId,
            @AuthenticationPrincipal JwtUserDetails currentUser) {
        return ResponseEntity.ok(problemService.deleteProblem(problemId, currentUser));
    }

    // Generator endpoints
    @PostMapping("/{problemId}/generators")
    public ResponseEntity<ApiResponse<TestcaseGeneratorDto>> createGenerator(
            @PathVariable Long problemId,
            @Valid @RequestBody TestcaseGeneratorDto request,
            @AuthenticationPrincipal JwtUserDetails currentUser) {
        return ResponseEntity.ok(problemAuthoringService.createGenerator(problemId, request, currentUser));
    }

    @GetMapping("/{problemId}/generators")
    public ResponseEntity<ApiResponse<PageResponse<TestcaseGeneratorDto>>> getGenerators(
            @PathVariable Long problemId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @AuthenticationPrincipal JwtUserDetails currentUser) {
        return ResponseEntity.ok(problemAuthoringService.getGenerators(problemId, page, size, currentUser));
    }

    // Testcase generation endpoints
    @PostMapping("/{problemId}/testcases/generate-inputs")
    public ResponseEntity<ApiResponse<TestcaseGenerationBatchDto>> generateInputs(
            @PathVariable Long problemId,
            @Valid @RequestBody GenerateInputsRequest request,
            @AuthenticationPrincipal JwtUserDetails currentUser) {
        return ResponseEntity.ok(problemAuthoringService.generateInputs(problemId, request, currentUser));
    }

    @PostMapping("/{problemId}/testcases/generate-outputs")
    public ResponseEntity<ApiResponse<TestcaseGenerationBatchDto>> generateOutputs(
            @PathVariable Long problemId,
            @Valid @RequestBody GenerateOutputsRequest request,
            @AuthenticationPrincipal JwtUserDetails currentUser) {
        return ResponseEntity.ok(problemAuthoringService.generateOutputs(problemId, request, currentUser));
    }

    @GetMapping("/{problemId}/testcase-batches")
    public ResponseEntity<ApiResponse<PageResponse<TestcaseGenerationBatchDto>>> getBatches(
            @PathVariable Long problemId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @AuthenticationPrincipal JwtUserDetails currentUser) {
        return ResponseEntity.ok(problemAuthoringService.getBatches(problemId, page, size, currentUser));
    }

    // Testcase endpoints
    @PostMapping("/{problemId}/testcases")
    public ResponseEntity<ApiResponse<List<TestcaseDto>>> createTestcases(
            @PathVariable Long problemId,
            @Valid @RequestBody List<CreateTestcaseRequest> requests,
            @AuthenticationPrincipal JwtUserDetails currentUser) {
        return ResponseEntity.ok(problemAuthoringService.createTestcases(problemId, requests, currentUser));
    }

    // Solution endpoint
    @PutMapping("/{problemId}/solution")
    public ResponseEntity<ApiResponse<ProblemSolutionDto>> upsertSolution(
            @PathVariable Long problemId,
            @Valid @RequestBody ProblemSolutionDto request,
            @AuthenticationPrincipal JwtUserDetails currentUser) {
        return ResponseEntity.ok(problemAuthoringService.upsertSolution(problemId, request, currentUser));
    }

    // Company endpoints
    @PutMapping("/{problemId}/companies")
    public ResponseEntity<ApiResponse<Void>> upsertCompanies(
            @PathVariable Long problemId,
            @Valid @RequestBody List<ProblemCompanyDto> requests,
            @AuthenticationPrincipal JwtUserDetails currentUser) {
        return ResponseEntity.ok(problemAuthoringService.upsertCompanies(problemId, requests, currentUser));
    }

    // User problem language preference
    @PutMapping("/me/problems/{slug}/language")
    public ResponseEntity<ApiResponse<Void>> updateProblemLanguage(
            @PathVariable String slug,
            @RequestBody Map<String, Long> request,
            @AuthenticationPrincipal JwtUserDetails currentUser) {
        Long languageId = request.get("languageId");
        // TODO: Implement user problem language preference
        return ResponseEntity.ok(ApiResponse.success(null, "Language preference updated"));
    }
}