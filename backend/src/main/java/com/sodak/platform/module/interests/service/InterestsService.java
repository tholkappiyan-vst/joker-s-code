package com.sodak.platform.module.interests.service;

import com.sodak.platform.common.dto.ApiResponse;
import com.sodak.platform.domain.entity.Interest;
import com.sodak.platform.domain.repository.InterestRepository;
import com.sodak.platform.module.interests.dto.InterestDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class InterestsService {

    private final InterestRepository interestRepository;

    public ApiResponse<List<InterestDto>> getInterests() {
        List<Interest> interests = interestRepository.findAllByOrderByInterestNameAsc();
        List<InterestDto> interestDtos = interests.stream()
                .map(this::toInterestDto)
                .collect(Collectors.toList());
        return ApiResponse.success(interestDtos);
    }

    private InterestDto toInterestDto(Interest interest) {
        return InterestDto.builder()
                .interestId(interest.getInterestId())
                .interestName(interest.getInterestName())
                .build();
    }
}