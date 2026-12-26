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
public class AuditLogDto {
    private Long auditId;
    private Long actorUserId;
    private String actorEmail;
    private String action;
    private String targetType;
    private String targetId;
    private String details;
    private Instant createdAt;
}