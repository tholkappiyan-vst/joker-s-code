package com.sodak.platform.module.track.controller;

import com.sodak.platform.common.dto.ApiResponse;
import com.sodak.platform.common.dto.PageResponse;
import com.sodak.platform.module.track.dto.*;
import com.sodak.platform.module.track.service.TrackService;
import com.sodak.platform.security.JwtUserDetails;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/tracks")
@RequiredArgsConstructor
@Tag(name = "Tracks", description = "Learning track endpoints")
public class TrackController {

    private final TrackService trackService;

    @GetMapping
    @Operation(summary = "List tracks with filters")
    public ApiResponse<PageResponse<TrackDto>> listTracks(
            @ModelAttribute TrackFilterRequest filter,
            @AuthenticationPrincipal JwtUserDetails currentUser) {
        return trackService.listTracks(filter, currentUser);
    }

    @GetMapping("/{trackId}")
    @Operation(summary = "Get track details")
    public ApiResponse<TrackDto> getTrack(
            @PathVariable Long trackId,
            @AuthenticationPrincipal JwtUserDetails currentUser) {
        return trackService.getTrack(trackId, currentUser);
    }

    @GetMapping("/{trackId}/problems")
    @Operation(summary = "Get all problems in a track")
    public ApiResponse<List<TrackProblemDto>> getTrackProblems(
            @PathVariable Long trackId,
            @AuthenticationPrincipal JwtUserDetails currentUser) {
        return trackService.getTrackProblems(trackId, currentUser);
    }

    @GetMapping("/{trackId}/problems/{problemId}")
    @Operation(summary = "Get specific problem in track by ID")
    public ApiResponse<TrackProblemDto> getTrackProblem(
            @PathVariable Long trackId,
            @PathVariable Long problemId,
            @AuthenticationPrincipal JwtUserDetails currentUser) {
        return trackService.getTrackProblem(trackId, problemId, currentUser);
    }

    @GetMapping("/{trackId}/problems/{slug}")
    @Operation(summary = "Get specific problem in track by slug")
    public ApiResponse<TrackProblemDto> getTrackProblemBySlug(
            @PathVariable Long trackId,
            @PathVariable String slug,
            @AuthenticationPrincipal JwtUserDetails currentUser) {
        return trackService.getTrackProblemBySlug(trackId, slug, currentUser);
    }

    @PostMapping("/{trackId}/enroll")
    @Operation(summary = "Enroll in a track")
    public ApiResponse<TrackEnrollmentDto> enroll(
            @PathVariable Long trackId,
            @AuthenticationPrincipal JwtUserDetails currentUser) {
        return trackService.enroll(trackId, currentUser);
    }

    @GetMapping("/{trackId}/enrollment")
    @Operation(summary = "Get my enrollment in a track")
    public ApiResponse<TrackEnrollmentDto> getEnrollment(
            @PathVariable Long trackId,
            @AuthenticationPrincipal JwtUserDetails currentUser) {
        return trackService.getEnrollment(trackId, currentUser);
    }

    @GetMapping("/my/enrollments")
    @Operation(summary = "Get my enrollments")
    public ApiResponse<PageResponse<TrackEnrollmentDto>> getMyEnrollments(
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @AuthenticationPrincipal JwtUserDetails currentUser) {
        return trackService.getMyEnrollments(status, page, size, currentUser);
    }

    @PutMapping("/{trackId}/problems/{problemId}/progress")
    @Operation(summary = "Update problem progress in track")
    public ApiResponse<Void> updateProgress(
            @PathVariable Long trackId,
            @PathVariable Long problemId,
            @RequestBody TrackProblemProgressDto progressDto,
            @AuthenticationPrincipal JwtUserDetails currentUser) {
        return trackService.updateProgress(trackId, problemId, progressDto, currentUser);
    }
}