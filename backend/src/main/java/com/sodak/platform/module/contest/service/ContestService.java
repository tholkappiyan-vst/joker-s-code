package com.sodak.platform.module.contest.service;

import com.sodak.platform.common.dto.ApiResponse;
import com.sodak.platform.common.dto.PageResponse;
import com.sodak.platform.common.exception.BusinessException;
import com.sodak.platform.domain.entity.Contest;
import com.sodak.platform.domain.entity.ContestRegistration;
import com.sodak.platform.domain.entity.ContestStandings;
import com.sodak.platform.domain.entity.User;
import com.sodak.platform.domain.repository.ContestRepository;
import com.sodak.platform.domain.repository.ContestRegistrationRepository;
import com.sodak.platform.domain.repository.ContestStandingsRepository;
import com.sodak.platform.module.contest.dto.ContestDto;
import com.sodak.platform.module.contest.dto.ContestFilterRequest;
import com.sodak.platform.module.contest.dto.ContestStandingsDto;
import com.sodak.platform.module.contest.mapper.ContestMapper;
import com.sodak.platform.security.JwtUserDetails;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class ContestService {

    private final ContestRepository contestRepository;
    private final ContestRegistrationRepository registrationRepository;
    private final ContestStandingsRepository standingsRepository;
    private final ContestMapper contestMapper;

    public ApiResponse<PageResponse<ContestDto>> getContests(ContestFilterRequest filter, JwtUserDetails currentUser) {
        Pageable pageable = PageRequest.of(
                filter.getPage(),
                Math.min(filter.getSize(), 100),
                Sort.by(Sort.Direction.ASC, "startTime")
        );

        Page<Contest> contests;
        if (filter.getStatus() != null) {
            Specification<Contest> spec = (root, query, cb) -> cb.equal(root.get("status"), filter.getStatus());
            contests = contestRepository.findAll(spec, pageable);
        } else if (currentUser.hasRole("ADMIN") || currentUser.hasRole("SUPERADMIN") || currentUser.hasRole("AUTHOR")) {
            // Authors can see their own contests in all states
            contests = contestRepository.findByAuthorId(currentUser.getUserId(), pageable);
        } else {
            // Public listing for candidates
            contests = contestRepository.findPublicContests(pageable);
        }

        return ApiResponse.success(PageResponse.of(contests.map(contestMapper::toDto)));
    }

    public ApiResponse<ContestDto> getContestProblem(Long contestId, String slug, JwtUserDetails currentUser) {
        Contest contest = contestRepository.findById(contestId)
                .orElseThrow(() -> new BusinessException("CONTEST_NOT_FOUND", "Contest not found"));

        if (!canViewContest(contest, currentUser)) {
            throw new BusinessException("ACCESS_DENIED", "You don't have access to this contest");
        }

        ContestDto dto = contestMapper.toDto(contest);
        dto.setRegistered(isRegistered(contestId, currentUser.getUserId()));
        return ApiResponse.success(dto);
    }

    public ApiResponse<ContestDto> getContest(Long contestId, JwtUserDetails currentUser) {
        Contest contest = contestRepository.findById(contestId)
                .orElseThrow(() -> new BusinessException("CONTEST_NOT_FOUND", "Contest not found"));

        if (!canViewContest(contest, currentUser)) {
            throw new BusinessException("ACCESS_DENIED", "You don't have access to this contest");
        }

        ContestDto dto = contestMapper.toDto(contest);
        dto.setRegistered(isRegistered(contestId, currentUser.getUserId()));
        return ApiResponse.success(dto);
    }

    @Transactional
    public ApiResponse<ContestDto> createContest(ContestDto request, JwtUserDetails currentUser) {
        Contest contest = contestMapper.toEntity(request);
        contest.setAuthor(currentUser.getUser());
        contest.setStatus(Contest.ContestStatus.DRAFT);
        contest = contestRepository.save(contest);
        log.info("Created contest: {} by user: {}", contest.getContestName(), currentUser.getUsername());
        return ApiResponse.success(contestMapper.toDto(contest), "Contest created successfully");
    }

    @Transactional
    public ApiResponse<ContestDto> updateContest(Long contestId, ContestDto request, JwtUserDetails currentUser) {
        Contest contest = contestRepository.findById(contestId)
                .orElseThrow(() -> new BusinessException("CONTEST_NOT_FOUND", "Contest not found"));

        if (!canModifyContest(contest, currentUser)) {
            throw new BusinessException("ACCESS_DENIED", "Not authorized to modify this contest");
        }

        contestMapper.updateEntity(contest, request);
        contest = contestRepository.save(contest);
        return ApiResponse.success(contestMapper.toDto(contest), "Contest updated successfully");
    }

    @Transactional
    public ApiResponse<Void> register(Long contestId, JwtUserDetails currentUser) {
        Contest contest = contestRepository.findById(contestId)
                .orElseThrow(() -> new BusinessException("CONTEST_NOT_FOUND", "Contest not found"));

        if (contest.getStatus() != Contest.ContestStatus.SCHEDULED && contest.getStatus() != Contest.ContestStatus.RUNNING) {
            throw new BusinessException("INVALID_STATUS", "Registration not open for this contest");
        }

        Instant now = Instant.now();
        if (now.isBefore(contest.getRegistrationStart()) || now.isAfter(contest.getRegistrationEnd())) {
            throw new BusinessException("REGISTRATION_CLOSED", "Registration period has ended");
        }

        if (registrationRepository.existsByContestIdAndCandidateId(contestId, currentUser.getUserId())) {
            throw new BusinessException("ALREADY_REGISTERED", "Already registered for this contest");
        }

        ContestRegistration registration = ContestRegistration.builder()
                .contest(contest)
                .candidate(currentUser.getUser())
                .status(ContestRegistration.RegistrationStatus.REGISTERED)
                .build();

        registrationRepository.save(registration);
        return ApiResponse.success(null, "Registered successfully");
    }

    @Transactional
    public ApiResponse<Void> unregister(Long contestId, JwtUserDetails currentUser) {
        ContestRegistration registration = registrationRepository.findByContestIdAndCandidateId(contestId, currentUser.getUserId())
                .orElseThrow(() -> new BusinessException("NOT_REGISTERED", "Not registered for this contest"));

        if (registration.getContest().getStatus() == Contest.ContestStatus.RUNNING) {
            throw new BusinessException("CONTEST_RUNNING", "Cannot unregister after contest started");
        }

        registration.setStatus(ContestRegistration.RegistrationStatus.CANCELLED);
        registration.setCancelledAt(Instant.now());
        registrationRepository.save(registration);
        return ApiResponse.success(null, "Unregistered successfully");
    }

    @Transactional
    public ApiResponse<Void> finishContest(Long contestId, JwtUserDetails currentUser) {
        ContestRegistration registration = registrationRepository.findByContestIdAndCandidateId(contestId, currentUser.getUserId())
                .orElseThrow(() -> new BusinessException("NOT_REGISTERED", "Not registered for this contest"));

        if (registration.getFinishedAt() != null) {
            throw new BusinessException("ALREADY_FINISHED", "Already finished this contest");
        }

        registration.setFinishedAt(Instant.now());
        registrationRepository.save(registration);
        return ApiResponse.success(null, "Contest finished successfully");
    }

    public ApiResponse<PageResponse<ContestStandingsDto>> getLeaderboard(Long contestId, int page, int size) {
        Pageable pageable = PageRequest.of(page, Math.min(size, 100));
        Page<ContestStandings> standings = standingsRepository.findByContestIdOrderByTotalScoreDescPenaltySecondsAscLastAcceptedAtAsc(contestId, pageable);
        return ApiResponse.success(PageResponse.of(standings.map(this::toStandingsDto)));
    }

    public ApiResponse<ContestStandingsDto> getMyStanding(Long contestId, JwtUserDetails currentUser) {
        Optional<ContestStandings> standing = standingsRepository.findByContestIdAndCandidateId(contestId, currentUser.getUserId());
        if (standing.isEmpty()) {
            return ApiResponse.success(ContestStandingsDto.builder()
                    .contestId(contestId)
                    .candidateId(currentUser.getUserId())
                    .rank(0)
                    .totalScore(java.math.BigDecimal.ZERO)
                    .solvedCount(0)
                    .penaltySeconds(0L)
                    .build());
        }
        return ApiResponse.success(toStandingsDto(standing.get()));
    }

    private boolean canViewContest(Contest contest, JwtUserDetails currentUser) {
        if (currentUser.hasRole("ADMIN") || currentUser.hasRole("SUPERADMIN")) return true;
        if (contest.getAuthor().getUserId().equals(currentUser.getUserId())) return true;
        if (contest.getIsPublic() && contest.getStatus() != Contest.ContestStatus.DRAFT) return true;
        return false;
    }

    private boolean canModifyContest(Contest contest, JwtUserDetails currentUser) {
        if (currentUser.hasRole("ADMIN") || currentUser.hasRole("SUPERADMIN")) return true;
        return contest.getAuthor().getUserId().equals(currentUser.getUserId());
    }

    private boolean isRegistered(Long contestId, Long userId) {
        return registrationRepository.existsByContestIdAndCandidateId(contestId, userId);
    }

    private ContestStandingsDto toStandingsDto(ContestStandings s) {
        return ContestStandingsDto.builder()
                .contestId(s.getContestRegistration().getContest().getContestId())
                .candidateId(s.getCandidate().getUserId())
                .totalScore(s.getTotalScore())
                .solvedCount(s.getSolvedCount())
                .penaltySeconds(s.getPenaltySeconds())
                .lastAcceptedAt(s.getLastAcceptedAt())
                .build();
    }
}