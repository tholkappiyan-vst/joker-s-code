package com.sodak.platform.module.track.mapper;

import com.sodak.platform.domain.entity.*;
import com.sodak.platform.module.track.dto.*;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import java.util.List;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring")
public interface TrackMapper {

    TrackMapper INSTANCE = Mappers.getMapper(TrackMapper.class);

    @Mapping(target = "authorId", expression = "java(track.getAuthor() != null ? track.getAuthor().getUserId() : null)")
    @Mapping(target = "authorName", expression = "java(track.getAuthor() != null ? track.getAuthor().getCandidateProfile() != null ? track.getAuthor().getCandidateProfile().getFullName() : track.getAuthor().getAuthorProfile() != null ? track.getAuthor().getAuthorProfile().getFullName() : track.getAuthor().getEmail() : null)")
    @Mapping(target = "problemCount", expression = "java(getProblemCount(track))")
    @Mapping(target = "enrollmentCount", expression = "java(getEnrollmentCount(track))")
    TrackDto toDto(Track track);

    @Mapping(target = "tagNames", expression = "java(getTagNames(tp.getProblem()))")
    @Mapping(target = "languageSlugs", expression = "java(getLanguageSlugs(tp))")
    @Mapping(target = "progress", expression = "java(getProgress(tp, enrollment))")
    @Mapping(target = "problemId", expression = "java(tp.getProblem().getProblemId())")
    @Mapping(target = "slug", expression = "java(tp.getProblem().getSlug())")
    @Mapping(target = "title", expression = "java(tp.getProblem().getTitle())")
    @Mapping(target = "difficulty", expression = "java(tp.getProblem().getDifficulty().name())")
    @Mapping(target = "problemOrder", source = "tp.orderIndex")
    TrackProblemDto toTrackProblemDto(TrackProblem tp, TrackEnrollment enrollment);

    @Mapping(target = "trackId", expression = "java(enrollment.getTrack().getTrackId())")
    @Mapping(target = "trackName", expression = "java(enrollment.getTrack().getTrackName())")
    @Mapping(target = "userId", expression = "java(enrollment.getCandidate().getUserId())")
    @Mapping(target = "userName", expression = "java(enrollment.getCandidate().getCandidateProfile() != null ? enrollment.getCandidate().getCandidateProfile().getFullName() : enrollment.getCandidate().getEmail())")
    @Mapping(target = "totalProblems", expression = "java(enrollment.getTrack().getTrackProblems() != null ? enrollment.getTrack().getTrackProblems().size() : 0)")
    TrackEnrollmentDto toEnrollmentDto(TrackEnrollment enrollment);

    default Integer getProblemCount(Track track) {
        return track.getTrackProblems() != null ? track.getTrackProblems().size() : 0;
    }

    default Long getEnrollmentCount(Track track) {
        return track.getEnrollments() != null ? track.getEnrollments().stream()
                .filter(e -> e.getStatus() == TrackEnrollment.EnrollmentStatus.ACTIVE
                        || e.getStatus() == TrackEnrollment.EnrollmentStatus.COMPLETED)
                .count() : 0;
    }

    default List<String> getTagNames(Problem problem) {
        return problem.getTags() != null ? problem.getTags().stream()
                .map(Tag::getTagName)
                .collect(Collectors.toList()) : List.of();
    }

    default List<String> getLanguageSlugs(TrackProblem tp) {
        return tp.getTrackProblemLanguages() != null ? tp.getTrackProblemLanguages().stream()
                .map(TrackProblemLanguage::getLanguage)
                .map(Language::getLanguageName)
                .collect(Collectors.toList()) : List.of();
    }

    default TrackProblemProgressDto getProgress(TrackProblem tp, TrackEnrollment enrollment) {
        if (enrollment == null) return null;
        TrackProblemProgress progress = enrollment.getProgress().stream()
                .filter(p -> p.getProblemId() != null
                        && p.getProblemId().equals(tp.getProblem().getProblemId()))
                .findFirst().orElse(null);
        if (progress == null) return null;
        return TrackProblemProgressDto.builder()
                .status(progress.getStatus().name())
                .solvedAt(progress.getSolvedAt())
                .bestSubmissionId(progress.getBestSubmissionId())
                .build();
    }

    default List<TrackProblemDto> toTrackProblemDtos(List<TrackProblem> trackProblems, TrackEnrollment enrollment) {
        return trackProblems.stream()
                .map(tp -> toTrackProblemDto(tp, enrollment))
                .collect(Collectors.toList());
    }
}
