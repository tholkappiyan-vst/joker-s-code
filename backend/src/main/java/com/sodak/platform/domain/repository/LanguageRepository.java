package com.sodak.platform.domain.repository;

import com.sodak.platform.domain.entity.Language;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LanguageRepository extends JpaRepository<Language, Long> {

    Optional<Language> findByJudge0LanguageId(Integer judge0LanguageId);

    List<Language> findByIsActiveTrue();

    Optional<Language> findByLanguageName(String languageName);
}