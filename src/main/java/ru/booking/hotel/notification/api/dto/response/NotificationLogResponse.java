package ru.booking.hotel.notification.api.dto.response;

import java.time.OffsetDateTime;
import java.util.UUID;

import ru.booking.hotel.notification.entity.NotificationChannel;
import ru.booking.hotel.notification.entity.NotificationLogStatus;

public record NotificationLogResponse(
        UUID id,
        UUID eventId,
        String eventType,
        UUID userId,
        NotificationChannel channel,
        NotificationLogStatus status,
        String recipient,
        String messageBody,
        String providerRef,
        String errorMessage,
        int attempt,
        OffsetDateTime scheduledAt,
        OffsetDateTime sentAt
) {
}

