package com.sodak.platform.module.companies.controller;

import com.sodak.platform.common.dto.ApiResponse;
import com.sodak.platform.common.dto.PageResponse;
import com.sodak.platform.domain.entity.Company;
import com.sodak.platform.domain.entity.Problem;
import com.sodak.platform.domain.repository.CompanyRepository;
import com.sodak.platform.domain.repository.ProblemCompanyRepository;
import com.sodak.platform.domain.repository.ProblemRepository;
import com.sodak.platform.module.problem.dto.ProblemDto;
import com.sodak.platform.module.problem.mapper.ProblemMapper;
import com.sodak.platform.security.JwtUserDetails;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/companies")
@RequiredArgsConstructor
@Tag(name = "Companies", description = "Company problem lookup endpoints")
public class CompaniesController {

    private final CompanyRepository companyRepository;
    private final ProblemCompanyRepository problemCompanyRepository;
    private final ProblemRepository problemRepository;
    private final ProblemMapper problemMapper;

    @GetMapping("/{slug}/problems")
    @Operation(summary = "Get problems for a company")
    public ResponseEntity<ApiResponse<PageResponse<ProblemDto>>> getCompanyProblems(
            @PathVariable String slug,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @AuthenticationPrincipal JwtUserDetails currentUser) {

        Company company = companyRepository.findBySlug(slug)
                .orElseThrow(() -> new RuntimeException("Company not found"));

        List<Long> problemIds = problemCompanyRepository.findByCompanyId(company.getCompanyId())
                .stream()
                .map(pc -> pc.getProblem().getProblemId())
                .collect(Collectors.toList());

        Pageable pageable = PageRequest.of(page, size);
        Page<Problem> problemPage = problemRepository.findByProblemIdIn(problemIds, pageable);

        PageResponse<ProblemDto> response = PageResponse.of(problemPage.map(problemMapper::toDto));
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}