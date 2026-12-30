package com.sodak.platform.module.problem.controller;

import com.sodak.platform.common.dto.ApiResponse;
import com.sodak.platform.domain.entity.Language;
import com.sodak.platform.domain.repository.LanguageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/languages")
@RequiredArgsConstructor
public class LanguageController {

    private final LanguageRepository languageRepository;

    @GetMapping
    public ResponseEntity<ApiResponse<List<Language>>> listActiveLanguages() {
        return ResponseEntity.ok(ApiResponse.success(languageRepository.findByIsActiveTrue()));
    }
}
