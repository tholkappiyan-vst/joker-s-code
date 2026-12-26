package com.sodak.platform.module.problem.mapper;

import com.sodak.platform.domain.entity.Problem;
import com.sodak.platform.domain.entity.User;
import com.sodak.platform.module.problem.dto.ProblemDto;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-12-25T21:41:15+0530",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 21.0.5 (Eclipse Adoptium)"
)
@Component
public class ProblemMapperImpl implements ProblemMapper {

    @Override
    public ProblemDto toDto(Problem problem) {
        if ( problem == null ) {
            return null;
        }

        ProblemDto.ProblemDtoBuilder problemDto = ProblemDto.builder();

        problemDto.authorId( problemAuthorUserId( problem ) );
        problemDto.tagIds( extractTagIds( problem.getTags() ) );
        problemDto.languageIds( extractLanguageIds( problem.getLanguages() ) );
        problemDto.companyIds( extractCompanyIds( problem.getCompanies() ) );
        problemDto.problemId( problem.getProblemId() );
        problemDto.slug( problem.getSlug() );
        problemDto.title( problem.getTitle() );
        problemDto.description( problem.getDescription() );
        problemDto.constraints( problem.getConstraints() );
        problemDto.difficulty( problem.getDifficulty() );
        problemDto.maxScore( problem.getMaxScore() );
        problemDto.timeLimitMs( problem.getTimeLimitMs() );
        problemDto.memoryLimitMb( problem.getMemoryLimitMb() );
        problemDto.status( problem.getStatus() );
        problemDto.visibility( problem.getVisibility() );
        problemDto.createdAt( problem.getCreatedAt() );
        problemDto.updatedAt( problem.getUpdatedAt() );

        problemDto.authorName( problem.getAuthor() != null ? problem.getAuthor().getCandidateProfile() != null ? problem.getAuthor().getCandidateProfile().getFullName() : problem.getAuthor().getAuthorProfile() != null ? problem.getAuthor().getAuthorProfile().getFullName() : problem.getAuthor().getEmail() : null );
        problemDto.hasSolution( problem.getSolutions() != null && !problem.getSolutions().isEmpty() );

        return problemDto.build();
    }

    @Override
    public ProblemDto toDetailDto(Problem problem) {
        if ( problem == null ) {
            return null;
        }

        ProblemDto.ProblemDtoBuilder problemDto = ProblemDto.builder();

        problemDto.authorId( problemAuthorUserId( problem ) );
        problemDto.tagIds( extractTagIds( problem.getTags() ) );
        problemDto.languageIds( extractLanguageIds( problem.getLanguages() ) );
        problemDto.companyIds( extractCompanyIds( problem.getCompanies() ) );
        problemDto.problemId( problem.getProblemId() );
        problemDto.slug( problem.getSlug() );
        problemDto.title( problem.getTitle() );
        problemDto.description( problem.getDescription() );
        problemDto.constraints( problem.getConstraints() );
        problemDto.difficulty( problem.getDifficulty() );
        problemDto.maxScore( problem.getMaxScore() );
        problemDto.timeLimitMs( problem.getTimeLimitMs() );
        problemDto.memoryLimitMb( problem.getMemoryLimitMb() );
        problemDto.status( problem.getStatus() );
        problemDto.visibility( problem.getVisibility() );
        problemDto.createdAt( problem.getCreatedAt() );
        problemDto.updatedAt( problem.getUpdatedAt() );

        problemDto.authorName( problem.getAuthor() != null ? problem.getAuthor().getCandidateProfile() != null ? problem.getAuthor().getCandidateProfile().getFullName() : problem.getAuthor().getAuthorProfile() != null ? problem.getAuthor().getAuthorProfile().getFullName() : problem.getAuthor().getEmail() : null );
        problemDto.hasSolution( problem.getSolutions() != null && !problem.getSolutions().isEmpty() );

        return problemDto.build();
    }

    @Override
    public Problem toEntity(ProblemDto dto) {
        if ( dto == null ) {
            return null;
        }

        Problem.ProblemBuilder problem = Problem.builder();

        problem.problemId( dto.getProblemId() );
        problem.slug( dto.getSlug() );
        problem.title( dto.getTitle() );
        problem.description( dto.getDescription() );
        problem.constraints( dto.getConstraints() );
        problem.difficulty( dto.getDifficulty() );
        problem.maxScore( dto.getMaxScore() );
        problem.timeLimitMs( dto.getTimeLimitMs() );
        problem.memoryLimitMb( dto.getMemoryLimitMb() );

        return problem.build();
    }

    @Override
    public void updateEntity(Problem problem, ProblemDto dto) {
        if ( dto == null ) {
            return;
        }

        problem.setProblemId( dto.getProblemId() );
        problem.setSlug( dto.getSlug() );
        problem.setTitle( dto.getTitle() );
        problem.setDescription( dto.getDescription() );
        problem.setConstraints( dto.getConstraints() );
        problem.setDifficulty( dto.getDifficulty() );
        problem.setMaxScore( dto.getMaxScore() );
        problem.setTimeLimitMs( dto.getTimeLimitMs() );
        problem.setMemoryLimitMb( dto.getMemoryLimitMb() );
        problem.setStatus( dto.getStatus() );
        problem.setVisibility( dto.getVisibility() );
        problem.setCreatedAt( dto.getCreatedAt() );
        problem.setUpdatedAt( dto.getUpdatedAt() );
    }

    private Long problemAuthorUserId(Problem problem) {
        if ( problem == null ) {
            return null;
        }
        User author = problem.getAuthor();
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
