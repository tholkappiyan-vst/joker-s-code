package com.sodak.platform.module.contest.mapper;

import com.sodak.platform.domain.entity.Contest;
import com.sodak.platform.domain.entity.ContestProblem;
import com.sodak.platform.domain.entity.Problem;
import com.sodak.platform.module.contest.dto.ContestDto;
import com.sodak.platform.module.contest.dto.ContestProblemDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;
import org.mapstruct.factory.Mappers;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring")
public interface ContestMapper {

    ContestMapper INSTANCE = Mappers.getMapper(ContestMapper.class);

    @Mapping(target = "authorId", source = "author.userId")
    @Mapping(target = "authorName", expression = "java(contest.getAuthor() != null ? contest.getAuthor().getCandidateProfile() != null ? contest.getAuthor().getCandidateProfile().getFullName() : contest.getAuthor().getAuthorProfile() != null ? contest.getAuthor().getAuthorProfile().getFullName() : contest.getAuthor().getEmail() : null)")
    @Mapping(target = "problems", source = "contestProblems", qualifiedByName = "mapProblems")
    ContestDto toDto(Contest contest);

    @Mapping(target = "author", ignore = true)
    @Mapping(target = "contestProblems", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Contest toEntity(ContestDto dto);

    @Mapping(target = "author", ignore = true)
    @Mapping(target = "contestProblems", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntity(@MappingTarget Contest contest, ContestDto dto);

    @Named("mapProblems")
    default List<ContestProblemDto> mapProblems(Set<ContestProblem> contestProblems) {
        if (contestProblems == null) return List.of();
        return contestProblems.stream()
                .map(cp -> ContestProblemDto.builder()
                        .problemId(cp.getProblem().getProblemId())
                        .slug(cp.getProblem().getSlug())
                        .title(cp.getProblem().getTitle())
                        .problemOrder(cp.getProblemOrder())
                        .points(cp.getPoints())
                        .build())
                .sorted((a, b) -> a.getProblemOrder().compareTo(b.getProblemOrder()))
                .collect(Collectors.toList());
    }
}