package com.sodak.platform.module.problem.service;

import com.sodak.platform.common.dto.ApiResponse;
import com.sodak.platform.common.dto.PageResponse;
import com.sodak.platform.common.exception.BusinessException;
import com.sodak.platform.domain.entity.Company;
import com.sodak.platform.domain.entity.Language;
import com.sodak.platform.domain.entity.Problem;
import com.sodak.platform.domain.entity.ProblemSolution;
import com.sodak.platform.domain.entity.Testcase;
import com.sodak.platform.domain.entity.TestcaseGenerationBatch;
import com.sodak.platform.domain.entity.TestcaseGenerator;
import com.sodak.platform.domain.entity.User;
import com.sodak.platform.domain.repository.CompanyRepository;
import com.sodak.platform.domain.repository.LanguageRepository;
import com.sodak.platform.domain.repository.ProblemRepository;
import com.sodak.platform.domain.repository.ProblemSolutionRepository;
import com.sodak.platform.domain.repository.TestcaseGenerationBatchRepository;
import com.sodak.platform.domain.repository.TestcaseGeneratorRepository;
import com.sodak.platform.domain.repository.TestcaseRepository;
import com.sodak.platform.module.problem.dto.*;
import com.sodak.platform.security.JwtUserDetails;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProblemAuthoringService {

    private final ProblemRepository problemRepository;
    private final TestcaseGeneratorRepository generatorRepository;
    private final TestcaseGenerationBatchRepository batchRepository;
    private final TestcaseRepository testcaseRepository;
    private final ProblemSolutionRepository solutionRepository;
    private final LanguageRepository languageRepository;
    private final CompanyRepository companyRepository;

    // Generator endpoints
    @Transactional
    public ApiResponse<TestcaseGeneratorDto> createGenerator(Long problemId, TestcaseGeneratorDto request, JwtUserDetails currentUser) {
        Problem problem = getAuthorizedProblem(problemId, currentUser);

        TestcaseGenerator generator = TestcaseGenerator.builder()
                .problem(problem)
                .language(request.getLanguageId() != null ? languageRepository.findById(request.getLanguageId()).orElse(null) : null)
                .generatorType(TestcaseGenerator.GeneratorType.valueOf(request.getGeneratorType()))
                .generatorConfig(request.getGeneratorConfig())
                .seed(request.getSeed())
                .createdBy(currentUser.getUser())
                .build();

        generator = generatorRepository.save(generator);
        return ApiResponse.success(toGeneratorDto(generator), "Generator created");
    }

    public ApiResponse<PageResponse<TestcaseGeneratorDto>> getGenerators(Long problemId, int page, int size, JwtUserDetails currentUser) {
        Problem problem = getAuthorizedProblem(problemId, currentUser);
        Pageable pageable = PageRequest.of(page, Math.min(size, 100), Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<TestcaseGenerator> generators = generatorRepository.findByProblemId(problemId, pageable);
        return ApiResponse.success(PageResponse.of(generators.map(this::toGeneratorDto)));
    }

    // Testcase generation endpoints
    @Transactional
    public ApiResponse<TestcaseGenerationBatchDto> generateInputs(Long problemId, GenerateInputsRequest request, JwtUserDetails currentUser) {
        Problem problem = getAuthorizedProblem(problemId, currentUser);

        TestcaseGenerator generator = generatorRepository.findById(request.getGeneratorId())
                .orElseThrow(() -> new BusinessException("GENERATOR_NOT_FOUND", "Generator not found"));

        if (!generator.getProblem().getProblemId().equals(problemId)) {
            throw new BusinessException("GENERATOR_MISMATCH", "Generator does not belong to this problem");
        }

        TestcaseGenerationBatch batch = TestcaseGenerationBatch.builder()
                .problem(problem)
                .generator(generator)
                .createdBy(currentUser.getUser())
                .status(TestcaseGenerationBatch.BatchStatus.PENDING)
                .build();

        batch = batchRepository.save(batch);

        // TODO: Async generation via @Async or message queue
        // For now, mark as completed with 0 count
        batch.setStatus(TestcaseGenerationBatch.BatchStatus.COMPLETED);
        batch.setGeneratedCount(0);
        batchRepository.save(batch);

        return ApiResponse.success(toBatchDto(batch), "Generation batch created");
    }

    @Transactional
    public ApiResponse<TestcaseGenerationBatchDto> generateOutputs(Long problemId, GenerateOutputsRequest request, JwtUserDetails currentUser) {
        Problem problem = getAuthorizedProblem(problemId, currentUser);

        TestcaseGenerationBatch batch = batchRepository.findById(request.getBatchId())
                .orElseThrow(() -> new BusinessException("BATCH_NOT_FOUND", "Batch not found"));

        if (!batch.getProblem().getProblemId().equals(problemId)) {
            throw new BusinessException("BATCH_MISMATCH", "Batch does not belong to this problem");
        }

        ProblemSolution solution = solutionRepository.findByProblemIdAndLanguageId(problemId, request.getLanguageId())
                .orElseThrow(() -> new BusinessException("SOLUTION_NOT_FOUND", "Reference solution not found for this language"));

        // TODO: Execute reference solution against batch inputs via Judge0
        // For now, mark as completed
        batch.setSolution(solution);
        batch.setStatus(TestcaseGenerationBatch.BatchStatus.COMPLETED);
        batchRepository.save(batch);

        return ApiResponse.success(toBatchDto(batch), "Outputs generated");
    }

    public ApiResponse<PageResponse<TestcaseGenerationBatchDto>> getBatches(Long problemId, int page, int size, JwtUserDetails currentUser) {
        Problem problem = getAuthorizedProblem(problemId, currentUser);
        Pageable pageable = PageRequest.of(page, Math.min(size, 100), Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<TestcaseGenerationBatch> batches = batchRepository.findByProblemId(problemId, pageable);
        return ApiResponse.success(PageResponse.of(batches.map(this::toBatchDto)));
    }

    // Testcase endpoints
    @Transactional
    public ApiResponse<List<TestcaseDto>> createTestcases(Long problemId, List<CreateTestcaseRequest> requests, JwtUserDetails currentUser) {
        Problem problem = getAuthorizedProblem(problemId, currentUser);

        List<Testcase> testcases = requests.stream().map(req -> {
            if (testcaseRepository.existsByProblemIdAndExecutionOrder(problemId, req.getExecutionOrder())) {
                throw new BusinessException("EXECUTION_ORDER_CONFLICT", "Execution order " + req.getExecutionOrder() + " already exists");
            }
            return Testcase.builder()
                    .problem(problem)
                    .batch(req.getBatchId() != null ? batchRepository.findById(req.getBatchId()).orElse(null) : null)
                    .inputData(req.getInputData())
                    .expectedOutput(req.getExpectedOutput())
                    .isSample(req.getIsSample())
                    .isHidden(req.getIsHidden())
                    .marks(req.getMarks())
                    .executionOrder(req.getExecutionOrder())
                    .build();
        }).collect(Collectors.toList());

        testcases = testcaseRepository.saveAll(testcases);
        return ApiResponse.success(testcases.stream().map(this::toTestcaseDto).collect(Collectors.toList()), "Testcases created");
    }

    // Solution endpoint
    @Transactional
    public ApiResponse<ProblemSolutionDto> upsertSolution(Long problemId, ProblemSolutionDto request, JwtUserDetails currentUser) {
        Problem problem = getAuthorizedProblem(problemId, currentUser);

        Language language = languageRepository.findById(request.getLanguageId())
                .orElseThrow(() -> new BusinessException("LANGUAGE_NOT_FOUND", "Language not found"));

        ProblemSolution solution = solutionRepository.findByProblemIdAndLanguageId(problemId, language.getLanguageId())
                .orElse(ProblemSolution.builder()
                        .problem(problem)
                        .language(language)
                        .createdBy(currentUser.getUser())
                        .build());

        solution.setSourceCode(request.getSourceCode());
        solution = solutionRepository.save(solution);

        return ApiResponse.success(toSolutionDto(solution), "Solution saved");
    }

    // Company endpoints
    @Transactional
    public ApiResponse<Void> upsertCompanies(Long problemId, List<ProblemCompanyDto> requests, JwtUserDetails currentUser) {
        Problem problem = getAuthorizedProblem(problemId, currentUser);

        // Clear existing and add new
        problem.getCompanies().clear();
        for (ProblemCompanyDto req : requests) {
            Company company = companyRepository.findById(req.getCompanyId())
                    .orElseThrow(() -> new BusinessException("COMPANY_NOT_FOUND", "Company not found: " + req.getCompanyId()));
            problem.getCompanies().add(company);
        }

        problemRepository.save(problem);
        return ApiResponse.success(null, "Companies updated");
    }

    private Problem getAuthorizedProblem(Long problemId, JwtUserDetails currentUser) {
        Problem problem = problemRepository.findById(problemId)
                .orElseThrow(() -> new BusinessException("PROBLEM_NOT_FOUND", "Problem not found"));

        if (!problem.getAuthor().getUserId().equals(currentUser.getUserId())
                && !currentUser.hasRole("ADMIN")
                && !currentUser.hasRole("SUPERADMIN")) {
            throw new BusinessException("ACCESS_DENIED", "Not authorized");
        }
        return problem;
    }

    // DTO mappers
    private TestcaseGeneratorDto toGeneratorDto(TestcaseGenerator g) {
        return TestcaseGeneratorDto.builder()
                .generatorId(g.getGeneratorId())
                .problemId(g.getProblem().getProblemId())
                .languageId(g.getLanguage() != null ? g.getLanguage().getLanguageId() : null)
                .generatorType(g.getGeneratorType().name())
                .generatorConfig(g.getGeneratorConfig())
                .seed(g.getSeed())
                .createdAt(g.getCreatedAt())
                .build();
    }

    private TestcaseGenerationBatchDto toBatchDto(TestcaseGenerationBatch b) {
        return TestcaseGenerationBatchDto.builder()
                .batchId(b.getBatchId())
                .problemId(b.getProblem().getProblemId())
                .generatorId(b.getGenerator() != null ? b.getGenerator().getGeneratorId() : null)
                .solutionId(b.getSolution() != null ? b.getSolution().getSolutionId() : null)
                .generatedCount(b.getGeneratedCount())
                .status(b.getStatus().name())
                .createdAt(b.getCreatedAt())
                .build();
    }

    private TestcaseDto toTestcaseDto(Testcase t) {
        return TestcaseDto.builder()
                .testcaseId(t.getTestcaseId())
                .problemId(t.getProblem().getProblemId())
                .batchId(t.getBatch() != null ? t.getBatch().getBatchId() : null)
                .inputData(t.getInputData())
                .expectedOutput(t.getExpectedOutput())
                .isSample(t.getIsSample())
                .isHidden(t.getIsHidden())
                .marks(t.getMarks())
                .executionOrder(t.getExecutionOrder())
                .createdAt(t.getCreatedAt())
                .build();
    }

    private ProblemSolutionDto toSolutionDto(ProblemSolution s) {
        return ProblemSolutionDto.builder()
                .solutionId(s.getSolutionId())
                .problemId(s.getProblem().getProblemId())
                .languageId(s.getLanguage().getLanguageId())
                .sourceCode(s.getSourceCode())
                .createdAt(s.getCreatedAt())
                .updatedAt(s.getUpdatedAt())
                .build();
    }
}