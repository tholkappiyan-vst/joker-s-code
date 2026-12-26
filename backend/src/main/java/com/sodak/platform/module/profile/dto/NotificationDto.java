package com.sodak.platform.module.profile.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationDto {
    private Long notificationId;
    private String title;
    private String message;
    private String type;
    private String deliveryStatus;
    private Instant deliveredAt;
    private Instant readAt;
    private Instant createdAt;
    private boolean read;
}