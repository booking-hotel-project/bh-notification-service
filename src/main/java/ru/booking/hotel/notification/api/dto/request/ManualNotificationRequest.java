package ru.booking.hotel.notification.api.dto.request;

import java.time.OffsetDateTime;
import java.util.Map;
import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import ru.booking.hotel.notification.entity.NotificationChannel;

public record ManualNotificationRequest(
        @NotNull UUID userId,
        @Size(max = 50) String phone,
        @NotBlank @Size(max = 100) String eventType,
        @NotNull NotificationChannel channel,
        Map<String, String> params,
        OffsetDateTime scheduledAt
) {
}

