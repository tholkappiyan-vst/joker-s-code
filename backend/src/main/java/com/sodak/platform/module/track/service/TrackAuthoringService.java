package com.sodak.platform.module.track.service;

import com.sodak.platform.common.dto.ApiResponse;
import com.sodak.platform.common.dto.PageResponse;
import com.sodak.platform.common.exception.BusinessException;
import com.sodak.platform.domain.entity.*;
import com.sodak.platform.domain.repository.*;
import com.sodak.platform.module.track.dto.TrackAuthoringDto;
import com.sodak.platform.module.track.dto.TrackDto;
import com.sodak.platform.module.track.dto.TrackProblemDto;
import com.sodak.platform.module.track.dto.TrackProblemInputDto;
import com.sodak.platform.module.track.mapper.TrackMapper;
import com.sodak.platform.security.JwtUserDetails;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class TrackAuthoringService {

    private final TrackRepository trackRepository;
    private final TrackProblemRepository trackProblemRepository;
    private final TrackProblemLanguageRepository trackProblemLanguageRepository;
    private final ProblemRepository problemRepository;
    private final LanguageRepository languageRepository;
    private final TrackMapper trackMapper;

    @Transactional
    public ApiResponse<TrackDto> createTrack(TrackAuthoringDto request, JwtUserDetails currentUser) {
        if (trackRepository.existsBySlug(request.getSlug())) {
            throw new BusinessException("SLUG_EXISTS", "Track slug already exists");
        }

        Track track = Track.builder()
                .slug(request.getSlug())
                .title(request.getTitle())
                .description(request.getDescription())
                .thumbnailUrl(request.getThumbnailUrl())
                .status(Track.TrackStatus.DRAFT)
                .difficulty(Track.TrackDifficulty.valueOf(request.getDifficulty().toUpperCase()))
                .estimatedHours(request.getEstimatedHours())
                .isPublic(request.getIsPublic() != null ? request.getIsPublic() : false)
                .author(currentUser.getUser())
                .build();

        track = trackRepository.save(track);

        if (request.getProblems() != null && !request.getProblems().isEmpty()) {
            for (TrackProblemInputDto p : request.getProblems()) {
                addProblemInternal(track, p);
            }
        }

        return ApiResponse.success(trackMapper.toDto(track), "Track created");
    }

    @Transactional
    public ApiResponse<TrackDto> updateTrack(Long trackId, TrackAuthoringDto request, JwtUserDetails currentUser) {
        Track track = getAuthorizedTrack(trackId, currentUser);

        if (track.getStatus() == Track.TrackStatus.ARCHIVED) {
            throw new BusinessException("INVALID_STATUS", "Cannot update archived track");
        }

        if (!track.getSlug().equals(request.getSlug()) && trackRepository.existsBySlug(request.getSlug())) {
            throw new BusinessException("SLUG_EXISTS", "Track slug already exists");
        }

        track.setTitle(request.getTitle());
        track.setDescription(request.getDescription());
        track.setThumbnailUrl(request.getThumbnailUrl());
        track.setDifficulty(Track.TrackDifficulty.valueOf(request.getDifficulty().toUpperCase()));
        track.setEstimatedHours(request.getEstimatedHours());
        track.setIsPublic(request.getIsPublic() != null ? request.getIsPublic() : track.getIsPublic());

        // Update problems if provided
        if (request.getProblems() != null) {
            // Remove existing problems
            trackProblemLanguageRepository.deleteByTrackProblemsTrackId(trackId);
            trackProblemRepository.deleteByTrackId(trackId);

            // Add new problems
            for (TrackProblemInputDto p : request.getProblems()) {
                addProblemInternal(track, p);
            }
        }

        track = trackRepository.save(track);
        return ApiResponse.success(trackMapper.toDto(track), "Track updated");
    }

    @Transactional
    public ApiResponse<Void> deleteTrack(Long trackId, JwtUserDetails currentUser) {
        Track track = getAuthorizedTrack(trackId, currentUser);

        if (track.getStatus() != Track.TrackStatus.DRAFT) {
            throw new BusinessException("INVALID_STATUS", "Only draft tracks can be deleted");
        }

        trackProblemLanguageRepository.deleteByTrackProblemsTrackId(trackId);
        trackProblemRepository.deleteByTrackId(trackId);
        trackRepository.delete(track);

        return ApiResponse.success(null, "Track deleted");
    }

    @Transactional
    public ApiResponse<Void> publishTrack(Long trackId, JwtUserDetails currentUser) {
        Track track = getAuthorizedTrack(trackId, currentUser);

        if (track.getStatus() != Track.TrackStatus.DRAFT) {
            throw new BusinessException("INVALID_STATUS", "Only draft tracks can be published");
        }

        long problemCount = trackProblemRepository.countByTrackId(trackId);
        if (problemCount == 0) {
            throw new BusinessException("NO_PROBLEMS", "Track must have at least one problem");
        }

        track.setStatus(Track.TrackStatus.PUBLISHED);
        trackRepository.save(track);
        return ApiResponse.success(null, "Track published");
    }

    @Transactional
    public ApiResponse<Void> archiveTrack(Long trackId, JwtUserDetails currentUser) {
        Track track = getAuthorizedTrack(trackId, currentUser);

        if (track.getStatus() == Track.TrackStatus.ARCHIVED) {
            throw new BusinessException("INVALID_STATUS", "Track already archived");
        }

        track.setStatus(Track.TrackStatus.ARCHIVED);
        trackRepository.save(track);
        return ApiResponse.success(null, "Track archived");
    }

    @Transactional
    public ApiResponse<TrackProblemDto> addProblem(Long trackId, TrackProblemInputDto request, JwtUserDetails currentUser) {
        Track track = getAuthorizedTrack(trackId, currentUser);

        if (track.getStatus() != Track.TrackStatus.DRAFT && track.getStatus() != Track.TrackStatus.PUBLISHED) {
            throw new BusinessException("INVALID_STATUS", "Cannot add problems to archived track");
        }

        TrackProblem tp = addProblemInternal(track, request);
        return ApiResponse.success(toProblemDto(tp), "Problem added to track");
    }

    @Transactional
    public ApiResponse<Void> updateProblemLanguages(Long trackId, Long problemId, List<Long> languageIds, JwtUserDetails currentUser) {
        Track track = getAuthorizedTrack(trackId, currentUser);

        TrackProblem tp = trackProblemRepository.findByTrackIdAndProblemId(trackId, problemId)
                .orElseThrow(() -> new BusinessException("PROBLEM_NOT_IN_TRACK", "Problem not found in this track"));

        // Delete existing languages
        trackProblemLanguageRepository.deleteByTrackProblemId(trackId, problemId);

        // Add new languages
        if (languageIds != null && !languageIds.isEmpty()) {
            for (Long langId : languageIds) {
                Language language = languageRepository.findById(langId)
                        .orElseThrow(() -> new BusinessException("LANGUAGE_NOT_FOUND", "Language not found: " + langId));

                TrackProblemLanguage tpl = TrackProblemLanguage.builder()
                        .trackProblem(tp)
                        .language(language)
                        .build();
                trackProblemLanguageRepository.save(tpl);
            }
        }

        return ApiResponse.success(null, "Problem languages updated");
    }

    public ApiResponse<PageResponse<TrackDto>> getMyTracks(int page, int size, JwtUserDetails currentUser) {
        Pageable pageable = PageRequest.of(page, Math.min(size, 100));
        Page<Track> trackPage = trackRepository.findByAuthorUserIdOrderByCreatedAtDesc(currentUser.getUserId(), pageable);
        return ApiResponse.success(PageResponse.of(trackPage.map(trackMapper::toDto)));
    }

    @Transactional
    public ApiResponse<Void> removeProblem(Long trackId, Long problemId, JwtUserDetails currentUser) {
        Track track = getAuthorizedTrack(trackId, currentUser);

        if (track.getStatus() == Track.TrackStatus.ARCHIVED) {
            throw new BusinessException("INVALID_STATUS", "Cannot remove problems from archived track");
        }

        TrackProblem tp = trackProblemRepository.findByTrackIdAndProblemId(trackId, problemId)
                .orElseThrow(() -> new BusinessException("PROBLEM_NOT_IN_TRACK", "Problem not found in this track"));

        trackProblemLanguageRepository.deleteByTrackProblemId(trackId, problemId);
        trackProblemRepository.delete(tp);
        return ApiResponse.success(null, "Problem removed from track");
    }

    public ApiResponse<List<TrackDto>> getMyTracks(JwtUserDetails currentUser) {
        List<Track> tracks = trackRepository.findByAuthorUserIdOrderByCreatedAtDesc(currentUser.getUserId());
        return ApiResponse.success(tracks.stream().map(trackMapper::toDto).collect(Collectors.toList()));
    }

    private Track getAuthorizedTrack(Long trackId, JwtUserDetails currentUser) {
        Track track = trackRepository.findById(trackId)
                .orElseThrow(() -> new BusinessException("TRACK_NOT_FOUND", "Track not found"));

        if (!track.getAuthor().getUserId().equals(currentUser.getUserId())
                && !currentUser.hasRole("ADMIN")
                && !currentUser.hasRole("SUPERADMIN")) {
            throw new BusinessException("ACCESS_DENIED", "Not authorized");
        }
        return track;
    }

    private TrackProblem addProblemInternal(Track track, TrackProblemInputDto request) {
        Problem problem = problemRepository.findById(request.getProblemId())
                .orElseThrow(() -> new BusinessException("PROBLEM_NOT_FOUND", "Problem not found"));

        if (trackProblemRepository.existsByTrackIdAndProblemId(track.getTrackId(), problem.getProblemId())) {
            throw new BusinessException("PROBLEM_EXISTS", "Problem already added to this track");
        }

        if (trackProblemRepository.existsByTrackIdAndOrderIndex(track.getTrackId(), request.getProblemOrder())) {
            throw new BusinessException("ORDER_CONFLICT", "Problem order already taken");
        }

        TrackProblem tp = TrackProblem.builder()
                .track(track)
                .problem(problem)
                .orderIndex(request.getProblemOrder())
                .estimatedMinutes(request.getEstimatedMinutes())
                .build();

        tp = trackProblemRepository.save(tp);

        if (request.getLanguageSlugs() != null) {
            for (String langSlug : request.getLanguageSlugs()) {
                Language language = languageRepository.findBySlug(langSlug)
                        .orElseThrow(() -> new BusinessException("LANGUAGE_NOT_FOUND", "Language not found: " + langSlug));

                TrackProblemLanguage tpl = TrackProblemLanguage.builder()
                        .trackProblem(tp)
                        .language(language)
                        .build();
                trackProblemLanguageRepository.save(tpl);
            }
        }

        return tp;
    }

    private com.sodak.platform.module.track.dto.TrackProblemDto toProblemDto(TrackProblem tp) {
        return com.sodak.platform.module.track.dto.TrackProblemDto.builder()
                .problemId(tp.getProblem().getProblemId())
                .slug(tp.getProblem().getSlug())
                .title(tp.getProblem().getTitle())
                .difficulty(tp.getProblem().getDifficulty().name())
                .problemOrder(tp.getOrderIndex())
                .estimatedMinutes(tp.getEstimatedMinutes())
                .build();
    }
}