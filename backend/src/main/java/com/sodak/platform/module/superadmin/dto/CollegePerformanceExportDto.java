package com.sodak.platform.module.superadmin.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CollegePerformanceExportDto {
    private Long collegeId;
    private String collegeName;
    private String domain;
    private Instant exportedAt;
    private List<StudentPerformanceDto> students;
    private CollegeStatsDto stats;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StudentPerformanceDto {
        private Long userId;
        private String email;
        private String firstName;
        private String lastName;
        private Integer solvedProblems;
        private Integer totalSubmissions;
        private Integer contestsRegistered;
        private Integer contestsCompleted;
        private Integer tracksCompleted;
        private Double averageScore;
        private String lastActiveAt;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CollegeStatsDto {
        private Integer totalStudents;
        private Integer activeStudents;
        private Integer totalSolvedProblems;
        private Integer totalSubmissions;
        private Integer totalContestRegistrations;
        private Integer totalTrackCompletions;
    }
}