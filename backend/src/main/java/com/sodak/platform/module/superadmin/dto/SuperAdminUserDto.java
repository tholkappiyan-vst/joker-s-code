package com.sodak.platform.module.superadmin.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SuperAdminUserDto {
    private Long userId;
    private String email;
    private String firstName;
    private String lastName;
    private String roleName; // ADMIN, AUTHOR, SUPERADMIN
    private Instant assignedAt;
    private Long assignedBy;
    private String collegeName;
    private String collegeDomain;
}