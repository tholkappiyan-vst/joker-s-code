package com.sodak.platform.module.interests.controller;

import com.sodak.platform.common.dto.ApiResponse;
import com.sodak.platform.module.interests.dto.InterestDto;
import com.sodak.platform.module.interests.service.InterestsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/interests")
@RequiredArgsConstructor
@Tag(name = "Interests", description = "Candidate interest lookup endpoints")
public class InterestsController {

    private final InterestsService interestsService;

    @GetMapping
    @Operation(summary = "List all interests")
    public ResponseEntity<ApiResponse<List<InterestDto>>> getInterests() {
        return ResponseEntity.ok(interestsService.getInterests());
    }
}