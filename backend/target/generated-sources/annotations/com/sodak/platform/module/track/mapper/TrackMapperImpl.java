package com.sodak.platform.module.track.mapper;

import com.sodak.platform.domain.entity.Track;
import com.sodak.platform.domain.entity.TrackEnrollment;
import com.sodak.platform.domain.entity.TrackProblem;
import com.sodak.platform.module.track.dto.TrackDto;
import com.sodak.platform.module.track.dto.TrackEnrollmentDto;
import com.sodak.platform.module.track.dto.TrackProblemDto;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-12-25T21:41:16+0530",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 21.0.5 (Eclipse Adoptium)"
)
@Component
public class TrackMapperImpl implements TrackMapper {

    @Override
    public TrackDto toDto(Track track) {
        if ( track == null ) {
            return null;
        }

        TrackDto.TrackDtoBuilder trackDto = TrackDto.builder();

        trackDto.trackId( track.getTrackId() );
        trackDto.slug( track.getSlug() );
        trackDto.title( track.getTitle() );
        trackDto.description( track.getDescription() );
        trackDto.thumbnailUrl( track.getThumbnailUrl() );
        trackDto.status( track.getStatus() );
        trackDto.difficulty( track.getDifficulty() );
        trackDto.estimatedHours( track.getEstimatedHours() );
        trackDto.isPublic( track.getIsPublic() );
        trackDto.createdAt( track.getCreatedAt() );
        trackDto.updatedAt( track.getUpdatedAt() );

        trackDto.authorName( track.getAuthor() != null ? track.getAuthor().getCandidateProfile() != null ? track.getAuthor().getCandidateProfile().getFullName() : track.getAuthor().getAuthorProfile() != null ? track.getAuthor().getAuthorProfile().getFullName() : track.getAuthor().getEmail() : null );
        trackDto.problemCount( getProblemCount(track) );
        trackDto.enrollmentCount( getEnrollmentCount(track) );

        return trackDto.build();
    }

    @Override
    public TrackProblemDto toTrackProblemDto(TrackProblem tp, TrackEnrollment enrollment) {
        if ( tp == null && enrollment == null ) {
            return null;
        }

        TrackProblemDto.TrackProblemDtoBuilder trackProblemDto = TrackProblemDto.builder();

        if ( tp != null ) {
            trackProblemDto.estimatedMinutes( tp.getEstimatedMinutes() );
        }
        trackProblemDto.tagNames( getTagNames(tp.getProblem()) );
        trackProblemDto.languageSlugs( getLanguageSlugs(tp) );
        trackProblemDto.progress( getProgress(tp, enrollment) );

        return trackProblemDto.build();
    }

    @Override
    public TrackEnrollmentDto toEnrollmentDto(TrackEnrollment enrollment) {
        if ( enrollment == null ) {
            return null;
        }

        TrackEnrollmentDto.TrackEnrollmentDtoBuilder trackEnrollmentDto = TrackEnrollmentDto.builder();

        trackEnrollmentDto.enrollmentId( enrollment.getEnrollmentId() );
        if ( enrollment.getStatus() != null ) {
            trackEnrollmentDto.status( enrollment.getStatus().name() );
        }
        trackEnrollmentDto.progressPercent( enrollment.getProgressPercent() );
        trackEnrollmentDto.completedProblems( enrollment.getCompletedProblems() );
        trackEnrollmentDto.enrolledAt( enrollment.getEnrolledAt() );
        trackEnrollmentDto.completedAt( enrollment.getCompletedAt() );

        return trackEnrollmentDto.build();
    }
}
