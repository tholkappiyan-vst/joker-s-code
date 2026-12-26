package com.sodak.platform.module.track.controller;

import com.sodak.platform.common.dto.ApiResponse;
import com.sodak.platform.common.dto.PageResponse;
import com.sodak.platform.module.track.dto.TrackAuthoringDto;
import com.sodak.platform.module.track.dto.TrackDto;
import com.sodak.platform.module.track.service.TrackAuthoringService;
import com.sodak.platform.security.JwtUserDetails;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/author/tracks")
@RequiredArgsConstructor
@Tag(name = "Track Authoring", description = "Author-only track management endpoints")
public class TrackAuthorListController {

    private final TrackAuthoringService authoringService;

    @PostMapping
    @Operation(summary = "Create new track")
    public ApiResponse<TrackDto> createTrack(
            @RequestBody TrackAuthoringDto request,
            @AuthenticationPrincipal JwtUserDetails currentUser) {
        return authoringService.createTrack(request, currentUser);
    }

    @GetMapping
    @Operation(summary = "List author's tracks")
    public ApiResponse<PageResponse<TrackDto>> getMyTracks(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @AuthenticationPrincipal JwtUserDetails currentUser) {
        return authoringService.getMyTracks(page, size, currentUser);
    }
}