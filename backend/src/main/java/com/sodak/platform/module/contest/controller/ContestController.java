package com.sodak.platform.module.contest.controller;

import com.sodak.platform.common.dto.ApiResponse;
import com.sodak.platform.common.dto.PageResponse;
import com.sodak.platform.module.contest.dto.ContestDto;
import com.sodak.platform.module.contest.dto.ContestFilterRequest;
import com.sodak.platform.module.contest.dto.ContestStandingsDto;
import com.sodak.platform.module.contest.service.ContestService;
import com.sodak.platform.security.JwtUserDetails;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/contests")
@RequiredArgsConstructor
public class ContestController {

    private final ContestService contestService;

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<ContestDto>>> getContests(
            @Valid ContestFilterRequest filter,
            @AuthenticationPrincipal JwtUserDetails currentUser) {
        return ResponseEntity.ok(contestService.getContests(filter, currentUser));
    }

    @GetMapping("/{contestId}")
    public ResponseEntity<ApiResponse<ContestDto>> getContest(
            @PathVariable Long contestId,
            @AuthenticationPrincipal JwtUserDetails currentUser) {
        return ResponseEntity.ok(contestService.getContest(contestId, currentUser));
    }

    @PostMapping("/{contestId}/registrations")
    public ResponseEntity<ApiResponse<Void>> register(
            @PathVariable Long contestId,
            @AuthenticationPrincipal JwtUserDetails currentUser) {
        return ResponseEntity.ok(contestService.register(contestId, currentUser));
    }

    @DeleteMapping("/{contestId}/registrations/me")
    public ResponseEntity<ApiResponse<Void>> unregister(
            @PathVariable Long contestId,
            @AuthenticationPrincipal JwtUserDetails currentUser) {
        return ResponseEntity.ok(contestService.unregister(contestId, currentUser));
    }

    @GetMapping("/{contestId}/problems")
    public ResponseEntity<ApiResponse<ContestDto>> getContestProblems(
            @PathVariable Long contestId,
            @AuthenticationPrincipal JwtUserDetails currentUser) {
        return ResponseEntity.ok(contestService.getContest(contestId, currentUser));
    }

    @GetMapping("/{contestId}/problems/{slug}")
    public ResponseEntity<ApiResponse<ContestDto>> getContestProblem(
            @PathVariable Long contestId,
            @PathVariable String slug,
            @AuthenticationPrincipal JwtUserDetails currentUser) {
        return ResponseEntity.ok(contestService.getContestProblem(contestId, slug, currentUser));
    }

    @GetMapping("/{contestId}/me/status")
    public ResponseEntity<ApiResponse<ContestDto>> getMyStatus(
            @PathVariable Long contestId,
            @AuthenticationPrincipal JwtUserDetails currentUser) {
        return ResponseEntity.ok(contestService.getContest(contestId, currentUser));
    }

    @GetMapping("/{contestId}/leaderboard")
    public ResponseEntity<ApiResponse<PageResponse<ContestStandingsDto>>> getLeaderboard(
            @PathVariable Long contestId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(contestService.getLeaderboard(contestId, page, size));
    }

    @GetMapping("/{contestId}/leaderboard/me")
    public ResponseEntity<ApiResponse<ContestStandingsDto>> getMyStanding(
            @PathVariable Long contestId,
            @AuthenticationPrincipal JwtUserDetails currentUser) {
        return ResponseEntity.ok(contestService.getMyStanding(contestId, currentUser));
    }

    @PostMapping("/{contestId}/finish")
    public ResponseEntity<ApiResponse<Void>> finishContest(
            @PathVariable Long contestId,
            @AuthenticationPrincipal JwtUserDetails currentUser) {
        return ResponseEntity.ok(contestService.finishContest(contestId, currentUser));
    }

    // Author endpoints
    @PostMapping
    public ResponseEntity<ApiResponse<ContestDto>> createContest(
            @Valid @RequestBody ContestDto request,
            @AuthenticationPrincipal JwtUserDetails currentUser) {
        return ResponseEntity.ok(contestService.createContest(request, currentUser));
    }

    @PutMapping("/{contestId}")
    public ResponseEntity<ApiResponse<ContestDto>> updateContest(
            @PathVariable Long contestId,
            @Valid @RequestBody ContestDto request,
            @AuthenticationPrincipal JwtUserDetails currentUser) {
        return ResponseEntity.ok(contestService.updateContest(contestId, request, currentUser));
    }
}