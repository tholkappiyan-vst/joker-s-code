package com.sodak.platform.module.profile.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@Data
@Builder
public class StatisticsDto {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OverallStatsDto {
        private Long userId;
        private Integer solvedProblems;
        private Integer totalSubmissions;
        private Integer contestsRegistered;
        private Integer contestsCompleted;
        private Integer tracksEnrolled;
        private Integer tracksCompleted;
        private Double acceptanceRate;
        private Integer currentStreak;
        private Integer maxStreak;
        private Instant lastActiveAt;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ProblemStatsDto {
        private Long userId;
        private Map<String, Integer> solvedByDifficulty; // EASY, MEDIUM, HARD
        private Map<String, Integer> solvedByTag;
        private Map<String, Integer> submissionsByLanguage;
        private List<RecentSubmissionDto> recentSubmissions;
        private Integer totalProblemsAttempted;
        private Integer totalProblemsSolved;

        @Data
        @Builder
        @NoArgsConstructor
        @AllArgsConstructor
        public static class RecentSubmissionDto {
            private Long submissionId;
            private String problemSlug;
            private String problemTitle;
            private String verdict;
            private String language;
            private Instant submittedAt;
        }
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ContestStatsDto {
        private Long userId;
        private Integer totalContests;
        private Integer contestsCompleted;
        private Integer contestsWon;
        private Integer contestsTop10;
        private Double averageRank;
        private Double averageScore;
        private Integer bestRank;
        private List<RecentContestDto> recentContests;

        @Data
        @Builder
        @NoArgsConstructor
        @AllArgsConstructor
        public static class RecentContestDto {
            private Long contestId;
            private String contestName;
            private String status;
            private Integer rank;
            private Double score;
            private Integer solvedCount;
            private Instant endTime;
        }
    }
}