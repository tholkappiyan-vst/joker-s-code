package com.sodak.platform.module.track.controller;

import com.sodak.platform.common.dto.ApiResponse;
import com.sodak.platform.module.track.dto.TrackAuthoringDto;
import com.sodak.platform.module.track.dto.TrackDto;
import com.sodak.platform.module.track.dto.TrackProblemDto;
import com.sodak.platform.module.track.dto.TrackProblemInputDto;
import com.sodak.platform.module.track.service.TrackAuthoringService;
import com.sodak.platform.security.JwtUserDetails;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/author/tracks/{trackId}")
@RequiredArgsConstructor
@Tag(name = "Track Authoring", description = "Author-only track management endpoints")
public class TrackAuthorController {

    private final TrackAuthoringService authoringService;

    @PatchMapping
    @Operation(summary = "Update track")
    public ApiResponse<TrackDto> updateTrack(
            @PathVariable Long trackId,
            @RequestBody TrackAuthoringDto request,
            @AuthenticationPrincipal JwtUserDetails currentUser) {
        return authoringService.updateTrack(trackId, request, currentUser);
    }

    @DeleteMapping
    @Operation(summary = "Delete track (draft only)")
    public ApiResponse<Void> deleteTrack(
            @PathVariable Long trackId,
            @AuthenticationPrincipal JwtUserDetails currentUser) {
        return authoringService.deleteTrack(trackId, currentUser);
    }

    @PostMapping("/publish")
    @Operation(summary = "Publish track")
    public ApiResponse<Void> publishTrack(
            @PathVariable Long trackId,
            @AuthenticationPrincipal JwtUserDetails currentUser) {
        return authoringService.publishTrack(trackId, currentUser);
    }

    @PostMapping("/archive")
    @Operation(summary = "Archive track")
    public ApiResponse<Void> archiveTrack(
            @PathVariable Long trackId,
            @AuthenticationPrincipal JwtUserDetails currentUser) {
        return authoringService.archiveTrack(trackId, currentUser);
    }

    @PostMapping("/problems")
    @Operation(summary = "Add problem to track")
    public ApiResponse<TrackProblemDto> addProblem(
            @PathVariable Long trackId,
            @RequestBody TrackProblemInputDto request,
            @AuthenticationPrincipal JwtUserDetails currentUser) {
        return authoringService.addProblem(trackId, request, currentUser);
    }

    @DeleteMapping("/problems/{problemId}")
    @Operation(summary = "Remove problem from track")
    public ApiResponse<Void> removeProblem(
            @PathVariable Long trackId,
            @PathVariable Long problemId,
            @AuthenticationPrincipal JwtUserDetails currentUser) {
        return authoringService.removeProblem(trackId, problemId, currentUser);
    }

    @PutMapping("/problems/{problemId}/languages")
    @Operation(summary = "Update permitted languages for track problem")
    public ApiResponse<Void> updateProblemLanguages(
            @PathVariable Long trackId,
            @PathVariable Long problemId,
            @RequestBody Map<String, List<Long>> request,
            @AuthenticationPrincipal JwtUserDetails currentUser) {
        List<Long> languageIds = request.get("languageIds");
        return authoringService.updateProblemLanguages(trackId, problemId, languageIds, currentUser);
    }
}