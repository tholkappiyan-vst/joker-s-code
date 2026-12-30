package com.sodak.platform.module.problem.mapper;

import com.sodak.platform.domain.entity.Problem;
import com.sodak.platform.domain.entity.Tag;
import com.sodak.platform.domain.entity.Language;
import com.sodak.platform.domain.entity.Company;
import com.sodak.platform.module.problem.dto.ProblemDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;
import org.mapstruct.factory.Mappers;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring")
public interface ProblemMapper {

    ProblemMapper INSTANCE = Mappers.getMapper(ProblemMapper.class);

    @Mapping(target = "authorId", source = "author.userId")
    @Mapping(target = "authorName", expression = "java(problem.getAuthor() != null ? problem.getAuthor().getCandidateProfile() != null ? problem.getAuthor().getCandidateProfile().getFullName() : problem.getAuthor().getAuthorProfile() != null ? problem.getAuthor().getAuthorProfile().getFullName() : problem.getAuthor().getEmail() : null)")
    @Mapping(target = "tagIds", source = "tags", qualifiedByName = "extractTagIds")
    @Mapping(target = "languageIds", source = "languages", qualifiedByName = "extractLanguageIds")
    @Mapping(target = "companyIds", source = "companies", qualifiedByName = "extractCompanyIds")
    @Mapping(target = "tags", source = "tags", qualifiedByName = "extractTagInfos")
    @Mapping(target = "supportedLanguages", source = "languages", qualifiedByName = "extractLanguageInfos")
    @Mapping(target = "hasSolution", expression = "java(problem.getSolutions() != null && !problem.getSolutions().isEmpty())")
    ProblemDto toDto(Problem problem);

    @Mapping(target = "authorId", source = "author.userId")
    @Mapping(target = "authorName", expression = "java(problem.getAuthor() != null ? problem.getAuthor().getCandidateProfile() != null ? problem.getAuthor().getCandidateProfile().getFullName() : problem.getAuthor().getAuthorProfile() != null ? problem.getAuthor().getAuthorProfile().getFullName() : problem.getAuthor().getEmail() : null)")
    @Mapping(target = "tagIds", source = "tags", qualifiedByName = "extractTagIds")
    @Mapping(target = "languageIds", source = "languages", qualifiedByName = "extractLanguageIds")
    @Mapping(target = "companyIds", source = "companies", qualifiedByName = "extractCompanyIds")
    @Mapping(target = "tags", source = "tags", qualifiedByName = "extractTagInfos")
    @Mapping(target = "supportedLanguages", source = "languages", qualifiedByName = "extractLanguageInfos")
    @Mapping(target = "hasSolution", expression = "java(problem.getSolutions() != null && !problem.getSolutions().isEmpty())")
    ProblemDto toDetailDto(Problem problem);

    @Mapping(target = "author", ignore = true)
    @Mapping(target = "tags", ignore = true)
    @Mapping(target = "languages", ignore = true)
    @Mapping(target = "companies", ignore = true)
    @Mapping(target = "solutions", ignore = true)
    @Mapping(target = "testcases", ignore = true)
    @Mapping(target = "generators", ignore = true)
    @Mapping(target = "batches", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "visibility", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Problem toEntity(ProblemDto dto);

    @Mapping(target = "author", ignore = true)
    @Mapping(target = "tags", ignore = true)
    @Mapping(target = "languages", ignore = true)
    @Mapping(target = "companies", ignore = true)
    @Mapping(target = "solutions", ignore = true)
    @Mapping(target = "testcases", ignore = true)
    @Mapping(target = "generators", ignore = true)
    @Mapping(target = "batches", ignore = true)
    void updateEntity(@MappingTarget Problem problem, ProblemDto dto);

    @Named("extractTagIds")
    default Set<Long> extractTagIds(Set<Tag> tags) {
        return tags == null ? Set.of() : tags.stream().map(Tag::getTagId).collect(Collectors.toSet());
    }

    @Named("extractLanguageIds")
    default Set<Long> extractLanguageIds(Set<Language> languages) {
        return languages == null ? Set.of() : languages.stream().map(Language::getLanguageId).collect(Collectors.toSet());
    }

    @Named("extractCompanyIds")
    default Set<Long> extractCompanyIds(Set<Company> companies) {
        return companies == null ? Set.of() : companies.stream().map(Company::getCompanyId).collect(Collectors.toSet());
    }

    @Named("extractTagInfos")
    default List<ProblemDto.TagInfo> extractTagInfos(Set<Tag> tags) {
        if (tags == null) return List.of();
        return tags.stream()
                .map(t -> ProblemDto.TagInfo.builder().tagId(t.getTagId()).tagName(t.getTagName()).build())
                .collect(Collectors.toList());
    }

    @Named("extractLanguageInfos")
    default List<ProblemDto.LanguageInfo> extractLanguageInfos(Set<Language> languages) {
        if (languages == null) return List.of();
        return languages.stream()
                .map(l -> ProblemDto.LanguageInfo.builder().languageId(l.getLanguageId()).languageName(l.getLanguageName()).build())
                .collect(Collectors.toList());
    }
}