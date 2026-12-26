package com.sodak.platform.module.track.service;

import com.sodak.platform.common.dto.ApiResponse;
import com.sodak.platform.common.dto.PageResponse;
import com.sodak.platform.common.exception.BusinessException;
import com.sodak.platform.domain.entity.*;
import com.sodak.platform.domain.repository.*;
import com.sodak.platform.module.track.dto.*;
import com.sodak.platform.module.track.mapper.TrackMapper;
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
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class TrackService {

    private final TrackRepository trackRepository;
    private final TrackProblemRepository trackProblemRepository;
    private final TrackProblemLanguageRepository trackProblemLanguageRepository;
    private final TrackEnrollmentRepository trackEnrollmentRepository;
    private final TrackProblemProgressRepository trackProblemProgressRepository;
    private final ProblemRepository problemRepository;
    private final LanguageRepository languageRepository;
    private final TrackMapper trackMapper;

    public ApiResponse<PageResponse<TrackDto>> listTracks(TrackFilterRequest filter, JwtUserDetails currentUser) {
        int page = filter.getPage() != null ? filter.getPage() : 0;
        int size = filter.getSize() != null ? filter.getSize() : 20;
        Sort sort = createSort(filter.getSortBy(), filter.getSortDir());
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<Track> tracks = trackRepository.findWithFilters(
                filter.getSearch(),
                filter.getStatus(),
                filter.getDifficulty(),
                filter.getAuthorId(),
                filter.getIsPublic(),
                currentUser != null ? currentUser.getUserId() : null,
                pageable
        );

        return ApiResponse.success(PageResponse.of(tracks.map(trackMapper::toDto)));
    }

    public ApiResponse<TrackDto> getTrack(Long trackId, JwtUserDetails currentUser) {
        Track track = trackRepository.findByIdWithDetails(trackId)
                .orElseThrow(() -> new BusinessException("TRACK_NOT_FOUND", "Track not found"));

        if (!track.getIsPublic() && (currentUser == null || (!track.getAuthor().getUserId().equals(currentUser.getUserId())
                && !currentUser.hasRole("ADMIN") && !currentUser.hasRole("SUPERADMIN")))) {
            throw new BusinessException("ACCESS_DENIED", "Track is not public");
        }

        return ApiResponse.success(trackMapper.toDto(track));
    }

    public ApiResponse<List<TrackProblemDto>> getTrackProblems(Long trackId, JwtUserDetails currentUser) {
        Track track = trackRepository.findByIdWithDetails(trackId)
                .orElseThrow(() -> new BusinessException("TRACK_NOT_FOUND", "Track not found"));

        TrackEnrollment enrollment = null;
        if (currentUser != null) {
            enrollment = trackEnrollmentRepository.findByTrackIdAndUserId(trackId, currentUser.getUserId()).orElse(null);
        }

        List<TrackProblem> trackProblems = trackProblemRepository.findByTrackIdOrderByOrderIndexAsc(trackId);
        List<TrackProblemDto> dtos = trackMapper.toTrackProblemDtos(trackProblems, enrollment);

        return ApiResponse.success(dtos);
    }

    public ApiResponse<TrackProblemDto> getTrackProblem(Long trackId, Long problemId, JwtUserDetails currentUser) {
        TrackProblem tp = trackProblemRepository.findByTrackIdAndProblemId(trackId, problemId)
                .orElseThrow(() -> new BusinessException("PROBLEM_NOT_IN_TRACK", "Problem not found in this track"));

        TrackEnrollment enrollment = null;
        if (currentUser != null) {
            enrollment = trackEnrollmentRepository.findByTrackIdAndUserId(trackId, currentUser.getUserId()).orElse(null);
        }

        return ApiResponse.success(trackMapper.toTrackProblemDto(tp, enrollment));
    }

    @Transactional
    public ApiResponse<TrackEnrollmentDto> enroll(Long trackId, JwtUserDetails currentUser) {
        Track track = trackRepository.findById(trackId)
                .orElseThrow(() -> new BusinessException("TRACK_NOT_FOUND", "Track not found"));

        if (!track.getIsPublic() && !track.getAuthor().getUserId().equals(currentUser.getUserId())) {
            throw new BusinessException("ACCESS_DENIED", "Cannot enroll in private track");
        }

        if (trackEnrollmentRepository.existsByTrackIdAndCandidateId(trackId, currentUser.getUserId())) {
            throw new BusinessException("ALREADY_ENROLLED", "Already enrolled in this track");
        }

        TrackEnrollment enrollment = TrackEnrollment.builder()
                .track(track)
                .candidate(currentUser.getUser())
                .status(TrackEnrollment.EnrollmentStatus.ACTIVE)
                .enrolledAt(Instant.now())
                .build();

        enrollment = trackEnrollmentRepository.save(enrollment);

        // Initialize progress for all track problems
        List<TrackProblem> trackProblems = trackProblemRepository.findByTrackIdOrderByOrderIndexAsc(trackId);
        for (TrackProblem tp : trackProblems) {
            TrackProblemProgress progress = TrackProblemProgress.builder()
                    .enrollment(enrollment)
                    .trackProblem(tp)
                    .status(TrackProblemProgress.ProgressStatus.NOT_STARTED)
                    .attemptsCount(0)
                    .build();
            trackProblemProgressRepository.save(progress);
        }

        return ApiResponse.success(trackMapper.toEnrollmentDto(enrollment), "Enrolled successfully");
    }

    public ApiResponse<TrackEnrollmentDto> getEnrollment(Long trackId, JwtUserDetails currentUser) {
        TrackEnrollment enrollment = trackEnrollmentRepository.findByTrackIdAndUserId(trackId, currentUser.getUserId())
                .orElseThrow(() -> new BusinessException("NOT_ENROLLED", "Not enrolled in this track"));

        return ApiResponse.success(trackMapper.toEnrollmentDto(enrollment));
    }

    public ApiResponse<PageResponse<TrackEnrollmentDto>> getMyEnrollments(
            String status, int page, int size, JwtUserDetails currentUser) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("enrolledAt").descending());
        Page<TrackEnrollment> enrollments;
        if (status != null) {
            TrackEnrollment.EnrollmentStatus enumStatus = TrackEnrollment.EnrollmentStatus.valueOf(status.toUpperCase());
            enrollments = trackEnrollmentRepository.findByUserIdAndStatus(currentUser.getUserId(), enumStatus, pageable);
        } else {
            enrollments = trackEnrollmentRepository.findByUserId(currentUser.getUserId(), pageable);
        }

        return ApiResponse.success(PageResponse.of(enrollments.map(trackMapper::toEnrollmentDto)));
    }

    public ApiResponse<TrackProblemDto> getTrackProblemBySlug(Long trackId, String slug, JwtUserDetails currentUser) {
        TrackProblem tp = trackProblemRepository.findByTrackIdAndProblemSlug(trackId, slug)
                .orElseThrow(() -> new BusinessException("PROBLEM_NOT_IN_TRACK", "Problem not found in this track"));

        TrackEnrollment enrollment = null;
        if (currentUser != null) {
            enrollment = trackEnrollmentRepository.findByTrackIdAndUserId(trackId, currentUser.getUserId()).orElse(null);
        }

        return ApiResponse.success(trackMapper.toTrackProblemDto(tp, enrollment));
    }

    @Transactional
    public ApiResponse<Void> updateProgress(Long trackId, Long problemId, TrackProblemProgressDto progressDto, JwtUserDetails currentUser) {
        TrackEnrollment enrollment = trackEnrollmentRepository.findByTrackIdAndUserId(trackId, currentUser.getUserId())
                .orElseThrow(() -> new BusinessException("NOT_ENROLLED", "Not enrolled in this track"));

        TrackProblem tp = trackProblemRepository.findByTrackIdAndProblemId(trackId, problemId)
                .orElseThrow(() -> new BusinessException("PROBLEM_NOT_IN_TRACK", "Problem not found in this track"));

        TrackProblemProgress progress = trackProblemProgressRepository.findByEnrollmentIdAndTrackProblemId(
                        enrollment.getEnrollmentId(), trackId, problemId)
                .orElseThrow(() -> new BusinessException("PROGRESS_NOT_FOUND", "Progress not found"));

        if (progressDto.getStatus() != null) {
            progress.setStatus(TrackProblemProgress.ProgressStatus.valueOf(progressDto.getStatus()));
            if (progress.getStatus() == TrackProblemProgress.ProgressStatus.COMPLETED && progress.getCompletedAt() == null) {
                progress.setCompletedAt(Instant.now());
            }
        }
        if (progressDto.getBestScore() != null && progressDto.getBestScore() > progress.getBestScore()) {
            progress.setBestScore(progressDto.getBestScore());
        }
        if (progressDto.getAttemptsCount() != null) {
            progress.setAttemptsCount(progress.getAttemptsCount() + progressDto.getAttemptsCount());
        }
        progress.setLastAttemptAt(Instant.now());

        trackProblemProgressRepository.save(progress);

        // Update overall progress - recalculate from progress records
        long totalProblems = trackProblemRepository.countByTrackId(trackId);
        long completedCount = trackProblemProgressRepository.findByEnrollmentId(enrollment.getEnrollmentId()).stream()
                .filter(p -> p.getStatus() == TrackProblemProgress.ProgressStatus.COMPLETED)
                .count();
        int progressPercent = totalProblems > 0 ? (int) (((double) completedCount / totalProblems) * 100) : 0;

        if (completedCount == totalProblems && totalProblems > 0 && enrollment.getStatus() == TrackEnrollment.EnrollmentStatus.ACTIVE) {
            enrollment.setStatus(TrackEnrollment.EnrollmentStatus.COMPLETED);
            enrollment.setCompletedAt(Instant.now());
        }
        trackEnrollmentRepository.save(enrollment);

        return ApiResponse.success(null, "Progress updated");
    }

    private Sort createSort(String sortBy, String sortDir) {
        String field = sortBy != null ? sortBy : "createdAt";
        Sort.Direction direction = "asc".equalsIgnoreCase(sortDir) ? Sort.Direction.ASC : Sort.Direction.DESC;
        return Sort.by(direction, field);
    }
}