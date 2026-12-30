package com.sodak.platform.module.profile.controller;

import com.sodak.platform.common.dto.ApiResponse;
import com.sodak.platform.common.dto.PageResponse;
import com.sodak.platform.module.problem.dto.SubmissionListDto;
import com.sodak.platform.module.problem.service.SubmissionService;
import com.sodak.platform.module.profile.dto.NotificationDto;
import com.sodak.platform.module.profile.dto.StatisticsDto;
import com.sodak.platform.module.profile.dto.UserProfileDto;
import com.sodak.platform.module.profile.service.UserProfileService;
import com.sodak.platform.security.JwtUserDetails;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Tag(name = "Profile & Statistics", description = "User profile, notifications, and statistics endpoints")
public class UserProfileController {

    private final UserProfileService userProfileService;
    private final SubmissionService submissionService;

    @GetMapping("/me")
    @Operation(summary = "Get current user profile")
    public ResponseEntity<ApiResponse<UserProfileDto>> getCurrentUserProfile(
            @AuthenticationPrincipal JwtUserDetails currentUser) {
        return ResponseEntity.ok(userProfileService.getCurrentUserProfile(currentUser));
    }

    @PatchMapping("/me")
    @Operation(summary = "Update current user profile")
    public ResponseEntity<ApiResponse<UserProfileDto>> updateCurrentUserProfile(
            @Valid @RequestBody UserProfileDto request,
            @AuthenticationPrincipal JwtUserDetails currentUser) {
        return ResponseEntity.ok(userProfileService.updateCurrentUserProfile(request, currentUser));
    }

    @DeleteMapping("/me")
    @Operation(summary = "Delete current user account")
    public ResponseEntity<ApiResponse<Void>> deleteCurrentUser(
            @AuthenticationPrincipal JwtUserDetails currentUser) {
        return ResponseEntity.ok(userProfileService.deleteCurrentUser(currentUser));
    }

    @GetMapping("/me/notifications")
    @Operation(summary = "Get current user notifications")
    public ResponseEntity<ApiResponse<PageResponse<NotificationDto>>> getNotifications(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) Boolean unreadOnly,
            @AuthenticationPrincipal JwtUserDetails currentUser) {
        return ResponseEntity.ok(userProfileService.getNotifications(page, size, unreadOnly, currentUser));
    }

    @PatchMapping("/me/notifications/{notificationId}/read")
    @Operation(summary = "Mark notification as read")
    public ResponseEntity<ApiResponse<Void>> markNotificationAsRead(
            @PathVariable Long notificationId,
            @AuthenticationPrincipal JwtUserDetails currentUser) {
        return ResponseEntity.ok(userProfileService.markNotificationAsRead(notificationId, currentUser));
    }

    @GetMapping("/me/submissions")
    @Operation(summary = "Get current user's submissions")
    public ResponseEntity<ApiResponse<PageResponse<SubmissionListDto>>> getUserSubmissions(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @AuthenticationPrincipal JwtUserDetails currentUser) {
        return ResponseEntity.ok(submissionService.getUserSubmissions(currentUser, page, size));
    }

    @GetMapping("/users/{userId}/statistics/overall")
    @Operation(summary = "Get user overall statistics")
    public ResponseEntity<ApiResponse<StatisticsDto.OverallStatsDto>> getOverallStatistics(
            @PathVariable Long userId,
            @AuthenticationPrincipal JwtUserDetails currentUser) {
        return ResponseEntity.ok(userProfileService.getOverallStatistics(userId, currentUser));
    }

    @GetMapping("/users/{userId}/statistics/problems")
    @Operation(summary = "Get user problem statistics")
    public ResponseEntity<ApiResponse<StatisticsDto.ProblemStatsDto>> getProblemStatistics(
            @PathVariable Long userId,
            @AuthenticationPrincipal JwtUserDetails currentUser) {
        return ResponseEntity.ok(userProfileService.getProblemStatistics(userId, currentUser));
    }

    @GetMapping("/users/{userId}/statistics/contests")
    @Operation(summary = "Get user contest statistics")
    public ResponseEntity<ApiResponse<StatisticsDto.ContestStatsDto>> getContestStatistics(
            @PathVariable Long userId,
            @AuthenticationPrincipal JwtUserDetails currentUser) {
        return ResponseEntity.ok(userProfileService.getContestStatistics(userId, currentUser));
    }
}