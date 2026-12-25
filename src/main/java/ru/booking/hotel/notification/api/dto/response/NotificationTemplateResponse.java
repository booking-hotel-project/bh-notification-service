package ru.booking.hotel.notification.api.dto.response;

import java.util.UUID;

import ru.booking.hotel.notification.entity.NotificationChannel;

public record NotificationTemplateResponse(
        UUID id,
        String eventType,
        NotificationChannel channel,
        String templateBody
) {
}

