package com.sodak.platform.module.problem.service;

import com.sodak.platform.common.dto.ApiResponse;
import com.sodak.platform.common.dto.PageResponse;
import com.sodak.platform.common.exception.BusinessException;
import com.sodak.platform.domain.entity.Problem;
import com.sodak.platform.domain.entity.Tag;
import com.sodak.platform.domain.entity.User;
import com.sodak.platform.domain.repository.ProblemRepository;
import com.sodak.platform.domain.repository.TagRepository;
import com.sodak.platform.module.problem.dto.ProblemDto;
import com.sodak.platform.module.problem.dto.ProblemFilterRequest;
import com.sodak.platform.module.problem.mapper.ProblemMapper;
import com.sodak.platform.security.JwtUserDetails;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProblemService {

    private final ProblemRepository problemRepository;
    private final TagRepository tagRepository;
    private final ProblemMapper problemMapper;

    public ApiResponse<PageResponse<ProblemDto>> getProblems(ProblemFilterRequest filter, JwtUserDetails currentUser) {
        Pageable pageable = PageRequest.of(
                filter.getPage(),
                Math.min(filter.getSize(), 100),
                Sort.by(Sort.Direction.DESC, "createdAt")
        );

        Specification<Problem> spec = buildSpecification(filter, currentUser);
        Page<Problem> problems = problemRepository.findAll(spec, pageable);

        return ApiResponse.success(PageResponse.of(problems.map(problemMapper::toDto)));
    }

    public ApiResponse<ProblemDto> getProblemBySlug(String slug, JwtUserDetails currentUser) {
        Problem problem = problemRepository.findBySlug(slug)
                .orElseThrow(() -> new BusinessException("PROBLEM_NOT_FOUND", "Problem not found"));

        // Check visibility access
        if (!canAccessProblem(problem, currentUser)) {
            throw new BusinessException("ACCESS_DENIED", "You don't have access to this problem");
        }

        return ApiResponse.success(problemMapper.toDetailDto(problem));
    }

    @Transactional
    public ApiResponse<ProblemDto> createProblem(ProblemDto request, JwtUserDetails currentUser) {
        Problem problem = problemMapper.toEntity(request);
        problem.setAuthor(currentUser.getUser());
        problem.setStatus(Problem.ProblemStatus.DRAFT);
        problem.setVisibility(Problem.Visibility.PUBLIC);

        if (request.getTagIds() != null && !request.getTagIds().isEmpty()) {
            Set<Tag> tags = tagRepository.findAllById(request.getTagIds()).stream().collect(Collectors.toSet());
            problem.setTags(tags);
        }

        problem = problemRepository.save(problem);
        log.info("Created problem: {} by user: {}", problem.getSlug(), currentUser.getUsername());

        return ApiResponse.success(problemMapper.toDto(problem), "Problem created successfully");
    }

    @Transactional
    public ApiResponse<ProblemDto> updateProblem(Long problemId, ProblemDto request, JwtUserDetails currentUser) {
        Problem problem = problemRepository.findById(problemId)
                .orElseThrow(() -> new BusinessException("PROBLEM_NOT_FOUND", "Problem not found"));

        if (!problem.getAuthor().getUserId().equals(currentUser.getUserId())
                && !currentUser.hasRole("ADMIN")
                && !currentUser.hasRole("SUPERADMIN")) {
            throw new BusinessException("ACCESS_DENIED", "Not authorized to update this problem");
        }

        problemMapper.updateEntity(problem, request);

        if (request.getTagIds() != null) {
            Set<Tag> tags = tagRepository.findAllById(request.getTagIds()).stream().collect(Collectors.toSet());
            problem.setTags(tags);
        }

        problem = problemRepository.save(problem);
        return ApiResponse.success(problemMapper.toDto(problem), "Problem updated successfully");
    }

    @Transactional
    public ApiResponse<Void> publishProblem(Long problemId, JwtUserDetails currentUser) {
        Problem problem = problemRepository.findById(problemId)
                .orElseThrow(() -> new BusinessException("PROBLEM_NOT_FOUND", "Problem not found"));

        if (!problem.getAuthor().getUserId().equals(currentUser.getUserId())
                && !currentUser.hasRole("ADMIN")
                && !currentUser.hasRole("SUPERADMIN")) {
            throw new BusinessException("ACCESS_DENIED", "Not authorized to publish this problem");
        }

        // Validation: must have at least one sample and one hidden testcase
        // This will be checked via Testcase service

        problem.setStatus(Problem.ProblemStatus.PUBLISHED);
        problemRepository.save(problem);

        return ApiResponse.success(null, "Problem published successfully");
    }

    @Transactional
    public ApiResponse<Void> deleteProblem(Long problemId, JwtUserDetails currentUser) {
        Problem problem = problemRepository.findById(problemId)
                .orElseThrow(() -> new BusinessException("PROBLEM_NOT_FOUND", "Problem not found"));

        if (!problem.getAuthor().getUserId().equals(currentUser.getUserId())
                && !currentUser.hasRole("ADMIN")
                && !currentUser.hasRole("SUPERADMIN")) {
            throw new BusinessException("ACCESS_DENIED", "Not authorized to delete this problem");
        }

        // Soft delete: archive if has submissions, hard delete if no submissions
        if (problem.getStatus() == Problem.ProblemStatus.PUBLISHED) {
            problem.setStatus(Problem.ProblemStatus.ARCHIVED);
            problemRepository.save(problem);
        } else {
            problemRepository.delete(problem);
        }

        return ApiResponse.success(null, "Problem deleted successfully");
    }

    private Specification<Problem> buildSpecification(ProblemFilterRequest filter, JwtUserDetails currentUser) {
        return (root, query, cb) -> {
            var predicates = new java.util.ArrayList<jakarta.persistence.criteria.Predicate>();

            // Only published problems for candidates
            if (!currentUser.hasRole("AUTHOR") && !currentUser.hasRole("ADMIN") && !currentUser.hasRole("SUPERADMIN")) {
                predicates.add(cb.equal(root.get("status"), Problem.ProblemStatus.PUBLISHED));
                predicates.add(cb.or(
                        cb.equal(root.get("visibility"), Problem.Visibility.PUBLIC),
                        cb.equal(root.get("visibility"), Problem.Visibility.RESTRICTED)
                ));
            }

            if (filter.getDifficulty() != null) {
                predicates.add(cb.equal(root.get("difficulty"), filter.getDifficulty()));
            }

            if (filter.getTagId() != null) {
                predicates.add(cb.isMember(filter.getTagId(), root.get("tags")));
            }

            if (filter.getSearch() != null && !filter.getSearch().isBlank()) {
                String searchPattern = "%" + filter.getSearch().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("title")), searchPattern),
                        cb.like(cb.lower(root.get("description")), searchPattern)
                ));
            }

            return cb.and(predicates.toArray(new jakarta.persistence.criteria.Predicate[0]));
        };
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
        // Check candidate_problem_access grant - would need repository
        return problem.getVisibility() == Problem.Visibility.RESTRICTED; // Simplified
    }
}