package ru.booking.hotel.notification.api.dto.response;

import java.util.UUID;

public record UserContactResponse(
        UUID userId,
        String phone,
        String name
) {
}

