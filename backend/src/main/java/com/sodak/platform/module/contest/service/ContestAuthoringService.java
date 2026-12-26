package com.sodak.platform.module.contest.service;

import com.sodak.platform.common.dto.ApiResponse;
import com.sodak.platform.common.dto.PageResponse;
import com.sodak.platform.common.exception.BusinessException;
import com.sodak.platform.domain.entity.Contest;
import com.sodak.platform.domain.entity.ContestProblem;
import com.sodak.platform.domain.entity.Problem;
import com.sodak.platform.domain.entity.User;
import com.sodak.platform.domain.repository.ContestProblemRepository;
import com.sodak.platform.domain.repository.ContestRepository;
import com.sodak.platform.domain.repository.ProblemRepository;
import com.sodak.platform.domain.repository.UserRepository;
import com.sodak.platform.module.contest.dto.ContestDto;
import com.sodak.platform.module.contest.dto.ContestProblemDto;
import com.sodak.platform.module.contest.dto.ContestScheduleDto;
import com.sodak.platform.module.contest.mapper.ContestMapper;
import com.sodak.platform.security.JwtUserDetails;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ContestAuthoringService {

    private final ContestRepository contestRepository;
    private final ContestProblemRepository contestProblemRepository;
    private final ProblemRepository problemRepository;
    private final UserRepository userRepository;
    private final ContestMapper contestMapper;

    @Transactional
    public ApiResponse<ContestDto> createContest(ContestDto request, JwtUserDetails currentUser) {
        User author = userRepository.findById(currentUser.getUserId())
                .orElseThrow(() -> new BusinessException("USER_NOT_FOUND", "Author not found"));

        Contest contest = Contest.builder()
                .contestName(request.getContestName())
                .description(request.getDescription())
                .author(author)
                .registrationStart(request.getRegistrationStart())
                .registrationEnd(request.getRegistrationEnd())
                .startTime(request.getStartTime())
                .endTime(request.getEndTime())
                .status(Contest.ContestStatus.DRAFT)
                .isPublic(request.getIsPublic() != null ? request.getIsPublic() : false)
                .build();

        contest = contestRepository.save(contest);
        return ApiResponse.success(contestMapper.toDto(contest), "Contest created");
    }

    public ApiResponse<PageResponse<ContestDto>> getMyContests(int page, int size, JwtUserDetails currentUser) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Contest> contestPage = contestRepository.findByAuthorUserId(currentUser.getUserId(), pageable);
        PageResponse<ContestDto> response = PageResponse.of(contestPage.map(contestMapper::toDto));
        return ApiResponse.success(response);
    }

    @Transactional
    public ApiResponse<ContestProblemDto> addProblem(Long contestId, ContestProblemDto request, JwtUserDetails currentUser) {
        Contest contest = getAuthorizedContest(contestId, currentUser);

        if (contest.getStatus() != Contest.ContestStatus.DRAFT && contest.getStatus() != Contest.ContestStatus.SCHEDULED) {
            throw new BusinessException("INVALID_STATUS", "Cannot add problems to running or completed contest");
        }

        Problem problem = problemRepository.findById(request.getProblemId())
                .orElseThrow(() -> new BusinessException("PROBLEM_NOT_FOUND", "Problem not found"));

        if (contestProblemRepository.existsByContestIdAndProblemId(contestId, problem.getProblemId())) {
            throw new BusinessException("PROBLEM_EXISTS", "Problem already added to this contest");
        }

        if (contestProblemRepository.existsByContestIdAndProblemOrder(contestId, request.getProblemOrder())) {
            throw new BusinessException("ORDER_CONFLICT", "Problem order already taken");
        }

        ContestProblem cp = ContestProblem.builder()
                .contest(contest)
                .problem(problem)
                .problemOrder(request.getProblemOrder())
                .points(request.getPoints())
                .build();

        cp = contestProblemRepository.save(cp);
        return ApiResponse.success(toDto(cp), "Problem added to contest");
    }

    @Transactional
    public ApiResponse<Void> removeProblem(Long contestId, Long problemId, JwtUserDetails currentUser) {
        Contest contest = getAuthorizedContest(contestId, currentUser);

        if (contest.getStatus() == Contest.ContestStatus.RUNNING || contest.getStatus() == Contest.ContestStatus.COMPLETED) {
            throw new BusinessException("INVALID_STATUS", "Cannot remove problems from running or completed contest");
        }

        ContestProblem cp = contestProblemRepository.findByContestIdAndProblemId(contestId, problemId)
                .orElseThrow(() -> new BusinessException("PROBLEM_NOT_IN_CONTEST", "Problem not found in this contest"));

        contestProblemRepository.delete(cp);
        return ApiResponse.success(null, "Problem removed from contest");
    }

    @Transactional
    public ApiResponse<Void> publishContest(Long contestId, JwtUserDetails currentUser) {
        Contest contest = getAuthorizedContest(contestId, currentUser);

        if (contest.getStatus() != Contest.ContestStatus.DRAFT) {
            throw new BusinessException("INVALID_STATUS", "Only draft contests can be published");
        }

        long problemCount = contestProblemRepository.countByContestId(contestId);
        if (problemCount == 0) {
            throw new BusinessException("NO_PROBLEMS", "Contest must have at least one problem");
        }

        if (contest.getStartTime().isBefore(Instant.now())) {
            throw new BusinessException("INVALID_TIME", "Start time must be in the future");
        }

        contest.setStatus(Contest.ContestStatus.SCHEDULED);
        contestRepository.save(contest);
        return ApiResponse.success(null, "Contest published and scheduled");
    }

    @Transactional
    public ApiResponse<Void> endContest(Long contestId, JwtUserDetails currentUser) {
        Contest contest = getAuthorizedContest(contestId, currentUser);

        if (contest.getStatus() != Contest.ContestStatus.RUNNING) {
            throw new BusinessException("INVALID_STATUS", "Only running contests can be ended");
        }

        contest.setStatus(Contest.ContestStatus.COMPLETED);
        contest.setEndTime(Instant.now());
        contestRepository.save(contest);
        return ApiResponse.success(null, "Contest ended");
    }

    @Transactional
    public ApiResponse<Void> deleteContest(Long contestId, JwtUserDetails currentUser) {
        Contest contest = getAuthorizedContest(contestId, currentUser);

        if (contest.getStatus() != Contest.ContestStatus.DRAFT) {
            throw new BusinessException("INVALID_STATUS", "Only draft contests can be deleted");
        }

        contestProblemRepository.deleteByContestId(contestId);
        contestRepository.delete(contest);
        return ApiResponse.success(null, "Contest deleted");
    }

    @Transactional
    public ApiResponse<Void> updateSchedule(Long contestId, ContestScheduleDto request, JwtUserDetails currentUser) {
        Contest contest = getAuthorizedContest(contestId, currentUser);

        if (contest.getStatus() == Contest.ContestStatus.COMPLETED) {
            throw new BusinessException("INVALID_STATUS", "Cannot reschedule completed contest");
        }

        if (request.getRegistrationStart() != null) contest.setRegistrationStart(request.getRegistrationStart());
        if (request.getRegistrationEnd() != null) contest.setRegistrationEnd(request.getRegistrationEnd());
        if (request.getStartTime() != null) contest.setStartTime(request.getStartTime());
        if (request.getEndTime() != null) contest.setEndTime(request.getEndTime());

        if (contest.getRegistrationStart().isAfter(contest.getRegistrationEnd())) {
            throw new BusinessException("INVALID_TIME", "Registration start must be before registration end");
        }
        if (contest.getRegistrationEnd().isAfter(contest.getEndTime())) {
            throw new BusinessException("INVALID_TIME", "Registration end must be before contest end");
        }
        if (contest.getStartTime().isAfter(contest.getEndTime())) {
            throw new BusinessException("INVALID_TIME", "Start time must be before end time");
        }

        contestRepository.save(contest);
        return ApiResponse.success(null, "Schedule updated");
    }

    public List<ContestProblemDto> getContestProblems(Long contestId, JwtUserDetails currentUser) {
        Contest contest = getAuthorizedContest(contestId, currentUser);
        return contestProblemRepository.findByContestIdOrderByProblemOrderAsc(contestId)
                .stream().map(this::toDto).collect(Collectors.toList());
    }

    private Contest getAuthorizedContest(Long contestId, JwtUserDetails currentUser) {
        Contest contest = contestRepository.findById(contestId)
                .orElseThrow(() -> new BusinessException("CONTEST_NOT_FOUND", "Contest not found"));

        if (!contest.getAuthor().getUserId().equals(currentUser.getUserId())
                && !currentUser.hasRole("ADMIN")
                && !currentUser.hasRole("SUPERADMIN")) {
            throw new BusinessException("ACCESS_DENIED", "Not authorized");
        }
        return contest;
    }

    private ContestProblemDto toDto(ContestProblem cp) {
        return ContestProblemDto.builder()
                .problemId(cp.getProblem().getProblemId())
                .slug(cp.getProblem().getSlug())
                .title(cp.getProblem().getTitle())
                .problemOrder(cp.getProblemOrder())
                .points(cp.getPoints())
                .build();
    }
}