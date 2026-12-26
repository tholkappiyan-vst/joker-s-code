package com.sodak.platform.module.contest.mapper;

import com.sodak.platform.domain.entity.Contest;
import com.sodak.platform.domain.entity.User;
import com.sodak.platform.module.contest.dto.ContestDto;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-12-25T21:41:15+0530",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 21.0.5 (Eclipse Adoptium)"
)
@Component
public class ContestMapperImpl implements ContestMapper {

    @Override
    public ContestDto toDto(Contest contest) {
        if ( contest == null ) {
            return null;
        }

        ContestDto.ContestDtoBuilder contestDto = ContestDto.builder();

        contestDto.authorId( contestAuthorUserId( contest ) );
        contestDto.problems( mapProblems( contest.getContestProblems() ) );
        contestDto.contestId( contest.getContestId() );
        contestDto.contestName( contest.getContestName() );
        contestDto.description( contest.getDescription() );
        contestDto.registrationStart( contest.getRegistrationStart() );
        contestDto.registrationEnd( contest.getRegistrationEnd() );
        contestDto.startTime( contest.getStartTime() );
        contestDto.endTime( contest.getEndTime() );
        contestDto.status( contest.getStatus() );
        contestDto.isPublic( contest.getIsPublic() );
        contestDto.createdAt( contest.getCreatedAt() );
        contestDto.updatedAt( contest.getUpdatedAt() );

        contestDto.authorName( contest.getAuthor() != null ? contest.getAuthor().getCandidateProfile() != null ? contest.getAuthor().getCandidateProfile().getFullName() : contest.getAuthor().getAuthorProfile() != null ? contest.getAuthor().getAuthorProfile().getFullName() : contest.getAuthor().getEmail() : null );

        return contestDto.build();
    }

    @Override
    public Contest toEntity(ContestDto dto) {
        if ( dto == null ) {
            return null;
        }

        Contest.ContestBuilder contest = Contest.builder();

        contest.contestId( dto.getContestId() );
        contest.contestName( dto.getContestName() );
        contest.description( dto.getDescription() );
        contest.registrationStart( dto.getRegistrationStart() );
        contest.registrationEnd( dto.getRegistrationEnd() );
        contest.startTime( dto.getStartTime() );
        contest.endTime( dto.getEndTime() );
        contest.isPublic( dto.getIsPublic() );

        return contest.build();
    }

    @Override
    public void updateEntity(Contest contest, ContestDto dto) {
        if ( dto == null ) {
            return;
        }

        contest.setContestId( dto.getContestId() );
        contest.setContestName( dto.getContestName() );
        contest.setDescription( dto.getDescription() );
        contest.setRegistrationStart( dto.getRegistrationStart() );
        contest.setRegistrationEnd( dto.getRegistrationEnd() );
        contest.setStartTime( dto.getStartTime() );
        contest.setEndTime( dto.getEndTime() );
        contest.setIsPublic( dto.getIsPublic() );
    }

    private Long contestAuthorUserId(Contest contest) {
        if ( contest == null ) {
            return null;
        }
        User author = contest.getAuthor();
        if ( author == null ) {
            return null;
        }
        Long userId = author.getUserId();
        if ( userId == null ) {
            return null;
        }
        return userId;
    }
}
