package com.sodak.platform.module.profile.service;

import com.sodak.platform.common.dto.ApiResponse;
import com.sodak.platform.common.dto.PageResponse;
import com.sodak.platform.common.exception.BusinessException;
import com.sodak.platform.domain.entity.AuditLog;
import com.sodak.platform.domain.entity.CandidateDashboardStats;
import com.sodak.platform.domain.entity.Notification;
import com.sodak.platform.domain.entity.User;
import com.sodak.platform.domain.repository.AuditLogRepository;
import com.sodak.platform.domain.repository.CandidateDashboardStatsRepository;
import com.sodak.platform.domain.repository.NotificationRepository;
import com.sodak.platform.domain.repository.StatisticsRepository;
import com.sodak.platform.domain.repository.UserRepository;
import com.sodak.platform.module.profile.dto.NotificationDto;
import com.sodak.platform.module.profile.dto.StatisticsDto;
import com.sodak.platform.module.profile.dto.UserProfileDto;
import com.sodak.platform.security.JwtUserDetails;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserProfileService {

    private final UserRepository userRepository;
    private final NotificationRepository notificationRepository;
    private final AuditLogRepository auditLogRepository;
    private final CandidateDashboardStatsRepository dashboardStatsRepository;
    private final StatisticsRepository statisticsRepository;

    public ApiResponse<UserProfileDto> getCurrentUserProfile(JwtUserDetails currentUser) {
        User user = userRepository.findById(currentUser.getUserId())
                .orElseThrow(() -> new BusinessException("USER_NOT_FOUND", "User not found"));
        return ApiResponse.success(UserProfileDto.from(user));
    }

    @Transactional
    public ApiResponse<UserProfileDto> updateCurrentUserProfile(UserProfileDto request, JwtUserDetails currentUser) {
        User user = userRepository.findById(currentUser.getUserId())
                .orElseThrow(() -> new BusinessException("USER_NOT_FOUND", "User not found"));

        // Update candidate profile if exists
        if (user.getCandidateProfile() != null) {
            if (request.getFirstName() != null) user.getCandidateProfile().setFirstName(request.getFirstName());
            if (request.getLastName() != null) user.getCandidateProfile().setLastName(request.getLastName());
            if (request.getBio() != null) user.getCandidateProfile().setBio(request.getBio());
            if (request.getProfileUrl() != null) user.getCandidateProfile().setProfileUrl(request.getProfileUrl());
        } else if (user.getAuthorProfile() != null) {
            if (request.getFirstName() != null) user.getAuthorProfile().setFirstName(request.getFirstName());
            if (request.getLastName() != null) user.getAuthorProfile().setLastName(request.getLastName());
            if (request.getBio() != null) user.getAuthorProfile().setBio(request.getBio());
            if (request.getProfileUrl() != null) user.getAuthorProfile().setProfileUrl(request.getProfileUrl());
        }

        userRepository.save(user);

        // Audit log
        AuditLog auditLog = AuditLog.builder()
                .actor(currentUser.getUserId() != null ? User.builder().userId(currentUser.getUserId()).build() : null)
                .action("UPDATE_PROFILE")
                .targetType("USER")
                .targetId(currentUser.getUserId().toString())
                .details("{\"updatedBy\":" + currentUser.getUserId() + "}")
                .build();
        auditLogRepository.save(auditLog);

        log.info("User {} updated profile", currentUser.getUserId());
        return ApiResponse.success(UserProfileDto.from(user), "Profile updated successfully");
    }

    @Transactional
    public ApiResponse<Void> deleteCurrentUser(JwtUserDetails currentUser) {
        User user = userRepository.findById(currentUser.getUserId())
                .orElseThrow(() -> new BusinessException("USER_NOT_FOUND", "User not found"));

        user.setAccountStatus(User.AccountStatus.DISABLED);
        user.setDeletedAt(Instant.now());
        userRepository.save(user);

        // Audit log
        AuditLog auditLog = AuditLog.builder()
                .actor(currentUser.getUserId() != null ? User.builder().userId(currentUser.getUserId()).build() : null)
                .action("DELETE_ACCOUNT")
                .targetType("USER")
                .targetId(currentUser.getUserId().toString())
                .details("{\"deletedBy\":" + currentUser.getUserId() + "}")
                .build();
        auditLogRepository.save(auditLog);

        log.info("User {} deleted own account", currentUser.getUserId());
        return ApiResponse.success(null, "Account deleted successfully");
    }

    public ApiResponse<PageResponse<NotificationDto>> getNotifications(int page, int size, Boolean unreadOnly, JwtUserDetails currentUser) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));

        Page<Notification> notificationPage;
        if (Boolean.TRUE.equals(unreadOnly)) {
            notificationPage = notificationRepository.findByUserIdAndReadAtIsNullOrderByCreatedAtDesc(currentUser.getUserId(), pageable);
        } else {
            notificationPage = notificationRepository.findByUserIdOrderByCreatedAtDesc(currentUser.getUserId(), pageable);
        }

        PageResponse<NotificationDto> response = PageResponse.of(notificationPage.map(this::toNotificationDto));
        return ApiResponse.success(response);
    }

    @Transactional
    public ApiResponse<Void> markNotificationAsRead(Long notificationId, JwtUserDetails currentUser) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new BusinessException("NOTIFICATION_NOT_FOUND", "Notification not found"));

        if (!notification.getUser().getUserId().equals(currentUser.getUserId())) {
            throw new BusinessException("FORBIDDEN", "Cannot mark another user's notification as read");
        }

        if (notification.getReadAt() == null) {
            notification.setReadAt(Instant.now());
            notificationRepository.save(notification);
        }

        return ApiResponse.success(null, "Notification marked as read");
    }

    public ApiResponse<StatisticsDto.OverallStatsDto> getOverallStatistics(Long userId, JwtUserDetails currentUser) {
        // Check permission - users can only view their own stats unless admin
        if (!currentUser.getUserId().equals(userId) && !hasAdminRole(currentUser)) {
            throw new BusinessException("FORBIDDEN", "Cannot view other user's statistics");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("USER_NOT_FOUND", "User not found"));

        // Query from mv_candidate_dashboard_stats materialized view
        CandidateDashboardStats stats = dashboardStatsRepository.findByCandidateId(userId)
                .orElse(CandidateDashboardStats.builder()
                        .candidateId(userId)
                        .solvedProblems(0L)
                        .totalSubmissions(0L)
                        .contestsRegistered(0L)
                        .tracksCompleted(0L)
                        .build());

        // Get tracks enrolled from database
        List<Object[]> tracksEnrolledResult = statisticsRepository.getTracksEnrolled(userId);
        int tracksEnrolled = tracksEnrolledResult.isEmpty() ? 0 : ((Number) tracksEnrolledResult.get(0)[0]).intValue();

        int totalSubmissions = stats.getTotalSubmissions().intValue();
        int solvedProblems = stats.getSolvedProblems().intValue();
        double acceptanceRate = totalSubmissions > 0
                ? (double) solvedProblems / totalSubmissions * 100.0
                : 0.0;

        StatisticsDto.OverallStatsDto result = StatisticsDto.OverallStatsDto.builder()
                .userId(userId)
                .solvedProblems(solvedProblems)
                .totalSubmissions(totalSubmissions)
                .contestsRegistered(stats.getContestsRegistered().intValue())
                .contestsCompleted(0) // Not in MV yet
                .tracksEnrolled(tracksEnrolled)
                .tracksCompleted(stats.getTracksCompleted().intValue())
                .acceptanceRate(Math.round(acceptanceRate * 100.0) / 100.0)
                .currentStreak(0) // Would need separate query
                .maxStreak(0) // Would need separate query
                .lastActiveAt(user.getUpdatedAt())
                .build();

        return ApiResponse.success(result);
    }

    public ApiResponse<StatisticsDto.ProblemStatsDto> getProblemStatistics(Long userId, JwtUserDetails currentUser) {
        if (!currentUser.getUserId().equals(userId) && !hasAdminRole(currentUser)) {
            throw new BusinessException("FORBIDDEN", "Cannot view other user's statistics");
        }

        List<Object[]> solvedByDifficulty = statisticsRepository.getSolvedByDifficulty(userId);
        Map<String, Integer> difficultyMap = solvedByDifficulty.stream()
                .collect(Collectors.toMap(
                        row -> row[0].toString(),
                        row -> ((Number) row[1]).intValue()
                ));

        List<Object[]> solvedByTag = statisticsRepository.getSolvedByTag(userId);
        Map<String, Integer> tagMap = solvedByTag.stream()
                .collect(Collectors.toMap(
                        row -> row[0].toString(),
                        row -> ((Number) row[1]).intValue()
                ));

        List<Object[]> submissionsByLanguage = statisticsRepository.getSubmissionsByLanguage(userId);
        Map<String, Integer> languageMap = submissionsByLanguage.stream()
                .collect(Collectors.toMap(
                        row -> row[0].toString(),
                        row -> ((Number) row[1]).intValue()
                ));

        List<Object[]> recentSubmissionsData = statisticsRepository.getRecentSubmissions(userId);
        List<StatisticsDto.ProblemStatsDto.RecentSubmissionDto> recentSubmissions = recentSubmissionsData.stream()
                .map(row -> StatisticsDto.ProblemStatsDto.RecentSubmissionDto.builder()
                        .submissionId(((Number) row[0]).longValue())
                        .problemSlug(row[1].toString())
                        .problemTitle(row[2].toString())
                        .verdict(row[3].toString())
                        .language(row[4].toString())
                        .submittedAt((Instant) row[5])
                        .build())
                .collect(Collectors.toList());

        int totalSolved = difficultyMap.values().stream().mapToInt(Integer::intValue).sum();
        int totalAttempted = languageMap.values().stream().mapToInt(Integer::intValue).sum();

        StatisticsDto.ProblemStatsDto stats = StatisticsDto.ProblemStatsDto.builder()
                .userId(userId)
                .solvedByDifficulty(difficultyMap)
                .solvedByTag(tagMap)
                .submissionsByLanguage(languageMap)
                .recentSubmissions(recentSubmissions)
                .totalProblemsAttempted(totalAttempted)
                .totalProblemsSolved(totalSolved)
                .build();

        return ApiResponse.success(stats);
    }

    public ApiResponse<StatisticsDto.ContestStatsDto> getContestStatistics(Long userId, JwtUserDetails currentUser) {
        if (!currentUser.getUserId().equals(userId) && !hasAdminRole(currentUser)) {
            throw new BusinessException("FORBIDDEN", "Cannot view other user's statistics");
        }

        List<Object[]> contestSummary = statisticsRepository.getContestSummary(userId);
        Object[] summary = contestSummary.isEmpty() ? null : contestSummary.get(0);

        List<Object[]> recentContestsData = statisticsRepository.getRecentContests(userId);
        List<StatisticsDto.ContestStatsDto.RecentContestDto> recentContests = recentContestsData.stream()
                .map(row -> {
                    Long rank = row[7] != null ? ((Number) row[7]).longValue() : null;
                    return StatisticsDto.ContestStatsDto.RecentContestDto.builder()
                            .contestId(((Number) row[0]).longValue())
                            .contestName(row[1].toString())
                            .status(row[2].toString())
                            .rank(rank != null ? rank.intValue() : null)
                            .score(row[3] != null ? ((Number) row[3]).doubleValue() : 0.0)
                            .solvedCount(row[4] != null ? ((Number) row[4]).intValue() : 0)
                            .endTime((Instant) row[6])
                            .build();
                })
                .collect(Collectors.toList());

        StatisticsDto.ContestStatsDto stats = StatisticsDto.ContestStatsDto.builder()
                .userId(userId)
                .totalContests(summary != null && summary[0] != null ? ((Number) summary[0]).intValue() : 0)
                .contestsCompleted(summary != null && summary[1] != null ? ((Number) summary[1]).intValue() : 0)
                .contestsWon(summary != null && summary[2] != null ? ((Number) summary[2]).intValue() : 0)
                .contestsTop10(summary != null && summary[3] != null ? ((Number) summary[3]).intValue() : 0)
                .averageRank(summary != null && summary[4] != null ? ((Number) summary[4]).doubleValue() : 0.0)
                .averageScore(summary != null && summary[5] != null ? ((Number) summary[5]).doubleValue() : 0.0)
                .bestRank(summary != null && summary[6] != null ? ((Number) summary[6]).intValue() : 0)
                .recentContests(recentContests)
                .build();

        return ApiResponse.success(stats);
    }

    private NotificationDto toNotificationDto(Notification notification) {
        return NotificationDto.builder()
                .notificationId(notification.getNotificationId())
                .title(notification.getTitle())
                .message(notification.getMessage())
                .type(notification.getType())
                .deliveryStatus(notification.getDeliveryStatus().name())
                .deliveredAt(notification.getDeliveredAt())
                .readAt(notification.getReadAt())
                .createdAt(notification.getCreatedAt())
                .read(notification.isRead())
                .build();
    }

    private boolean hasAdminRole(JwtUserDetails currentUser) {
        return currentUser.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN") || a.getAuthority().equals("ROLE_SUPERADMIN"));
    }
}