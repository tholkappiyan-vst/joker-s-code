package com.sodak.platform.module.contest.controller;

import com.sodak.platform.common.dto.ApiResponse;
import com.sodak.platform.common.dto.PageResponse;
import com.sodak.platform.module.contest.dto.ContestDto;
import com.sodak.platform.module.contest.service.ContestAuthoringService;
import com.sodak.platform.security.JwtUserDetails;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/author/contests")
@RequiredArgsConstructor
@Tag(name = "Contest Authoring", description = "Author-only contest management endpoints")
public class ContestAuthorListController {

    private final ContestAuthoringService authoringService;

    @PostMapping
    @Operation(summary = "Create new contest")
    public ApiResponse<ContestDto> createContest(
            @RequestBody ContestDto request,
            @AuthenticationPrincipal JwtUserDetails currentUser) {
        return authoringService.createContest(request, currentUser);
    }

    @GetMapping
    @Operation(summary = "List author's contests")
    public ApiResponse<PageResponse<ContestDto>> getMyContests(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @AuthenticationPrincipal JwtUserDetails currentUser) {
        return authoringService.getMyContests(page, size, currentUser);
    }
}