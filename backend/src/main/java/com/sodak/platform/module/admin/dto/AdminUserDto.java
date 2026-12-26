package com.sodak.platform.module.admin.dto;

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
public class AdminUserDto {
    private Long userId;
    private String email;
    private User.AccountStatus accountStatus;
    private Instant createdAt;
    private Instant approvedAt;
    private Long approvedBy;
    private Instant rejectedAt;
    private Long rejectedBy;
    private String rejectionReason;
    private Instant deletedAt;
    private Set<String> roles;
    private String firstName;
    private String lastName;
    private String collegeDomain;

    public static AdminUserDto from(User user) {
        return AdminUserDto.builder()
                .userId(user.getUserId())
                .email(user.getEmail())
                .accountStatus(user.getAccountStatus())
                .createdAt(user.getCreatedAt())
                .approvedAt(user.getApprovedAt())
                .approvedBy(user.getApprovedBy())
                .rejectedAt(user.getRejectedAt())
                .rejectedBy(user.getRejectedBy())
                .rejectionReason(user.getRejectionReason())
                .deletedAt(user.getDeletedAt())
                .roles(user.getRoles() != null ? user.getRoles().stream()
                        .map(r -> r.getRoleName().name())
                        .collect(java.util.stream.Collectors.toSet()) : Set.of())
                .firstName(user.getCandidateProfile() != null ? user.getCandidateProfile().getFirstName() : null)
                .lastName(user.getCandidateProfile() != null ? user.getCandidateProfile().getLastName() : null)
                .build();
    }
}