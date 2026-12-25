package ru.booking.hotel.notification.api.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import ru.booking.hotel.notification.entity.NotificationChannel;

public record NotificationTemplateRequest(
        @NotBlank @Size(max = 100) String eventType,
        @NotNull NotificationChannel channel,
        @NotBlank String templateBody
) {
}

