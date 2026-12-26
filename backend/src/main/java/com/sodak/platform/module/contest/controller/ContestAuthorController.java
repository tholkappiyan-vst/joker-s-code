package com.sodak.platform.module.contest.controller;

import com.sodak.platform.common.dto.ApiResponse;
import com.sodak.platform.module.contest.dto.ContestProblemDto;
import com.sodak.platform.module.contest.dto.ContestScheduleDto;
import com.sodak.platform.module.contest.service.ContestAuthoringService;
import com.sodak.platform.security.JwtUserDetails;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/author/contests/{contestId}")
@RequiredArgsConstructor
@Tag(name = "Contest Authoring", description = "Author-only contest management endpoints")
public class ContestAuthorController {

    private final ContestAuthoringService authoringService;

    @PostMapping("/problems")
    @Operation(summary = "Add problem to contest")
    public ApiResponse<ContestProblemDto> addProblem(
            @PathVariable Long contestId,
            @RequestBody ContestProblemDto request,
            @AuthenticationPrincipal JwtUserDetails currentUser) {
        return authoringService.addProblem(contestId, request, currentUser);
    }

    @DeleteMapping("/problems/{problemId}")
    @Operation(summary = "Remove problem from contest")
    public ApiResponse<Void> removeProblem(
            @PathVariable Long contestId,
            @PathVariable Long problemId,
            @AuthenticationPrincipal JwtUserDetails currentUser) {
        return authoringService.removeProblem(contestId, problemId, currentUser);
    }

    @GetMapping("/problems")
    @Operation(summary = "Get all problems in contest (author view)")
    public ApiResponse<List<ContestProblemDto>> getProblems(
            @PathVariable Long contestId,
            @AuthenticationPrincipal JwtUserDetails currentUser) {
        List<ContestProblemDto> problems = authoringService.getContestProblems(contestId, currentUser);
        return ApiResponse.success(problems);
    }

    @PostMapping("/publish")
    @Operation(summary = "Publish/schedule contest")
    public ApiResponse<Void> publish(
            @PathVariable Long contestId,
            @AuthenticationPrincipal JwtUserDetails currentUser) {
        return authoringService.publishContest(contestId, currentUser);
    }

    @PostMapping("/end")
    @Operation(summary = "End running contest")
    public ApiResponse<Void> end(
            @PathVariable Long contestId,
            @AuthenticationPrincipal JwtUserDetails currentUser) {
        return authoringService.endContest(contestId, currentUser);
    }

    @PutMapping("/schedule")
    @Operation(summary = "Update contest schedule")
    public ApiResponse<Void> updateSchedule(
            @PathVariable Long contestId,
            @RequestBody ContestScheduleDto request,
            @AuthenticationPrincipal JwtUserDetails currentUser) {
        return authoringService.updateSchedule(contestId, request, currentUser);
    }

    @DeleteMapping
    @Operation(summary = "Delete contest (draft only)")
    public ApiResponse<Void> deleteContest(
            @PathVariable Long contestId,
            @AuthenticationPrincipal JwtUserDetails currentUser) {
        return authoringService.deleteContest(contestId, currentUser);
    }
}