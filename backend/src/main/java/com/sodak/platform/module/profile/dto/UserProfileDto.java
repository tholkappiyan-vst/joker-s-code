package com.sodak.platform.module.profile.dto;

import com.sodak.platform.domain.entity.User;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.Set;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserProfileDto {
    private Long userId;
    private String email;
    private User.AccountStatus accountStatus;
    private Instant createdAt;
    private Instant updatedAt;
    private Set<String> roles;

    // Profile fields
    private String firstName;
    private String lastName;
    private String bio;
    private String profileUrl;
    private String cityName;
    private String countryName;
    private String collegeName;
    private String collegeDomain;
    private Instant joinedAt;

    public static UserProfileDto from(User user) {
        return UserProfileDto.builder()
                .userId(user.getUserId())
                .email(user.getEmail())
                .accountStatus(user.getAccountStatus())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .roles(user.getRoles() != null ? user.getRoles().stream()
                        .map(r -> r.getRoleName().name())
                        .collect(java.util.stream.Collectors.toSet()) : Set.of())
                .firstName(user.getCandidateProfile() != null ? user.getCandidateProfile().getFirstName() : null)
                .lastName(user.getCandidateProfile() != null ? user.getCandidateProfile().getLastName() : null)
                .bio(user.getCandidateProfile() != null ? user.getCandidateProfile().getBio() : null)
                .profileUrl(user.getCandidateProfile() != null ? user.getCandidateProfile().getProfileUrl() : null)
                .cityName(user.getCandidateProfile() != null && user.getCandidateProfile().getCity() != null
                        ? user.getCandidateProfile().getCity().getCityName() : null)
                .countryName(user.getCandidateProfile() != null && user.getCandidateProfile().getCity() != null
                        ? user.getCandidateProfile().getCity().getCountry().getCountryName() : null)
                .joinedAt(user.getCandidateProfile() != null ? user.getCandidateProfile().getJoinedAt() : null)
                .build();
    }
}