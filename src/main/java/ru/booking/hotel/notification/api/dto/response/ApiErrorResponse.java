package ru.booking.hotel.notification.api.dto.response;

public record ApiErrorResponse(
        String code,
        String message
) {
}

