package com.taxi.notification.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class NotificationRequest {
    @NotNull
    private Long tripId;
    @NotBlank
    private String recipientType;
    @NotNull
    private Long recipientId;
    @NotBlank
    private String message;
}
