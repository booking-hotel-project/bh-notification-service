package ru.booking.hotel.notification.util;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Map;

import org.junit.jupiter.api.Test;

class TemplateRendererTest {

    @Test
    void rendersKnownPlaceholdersAndRemovesUnknownOnes() {
        String result = TemplateRenderer.render(
                "Здравствуйте, {{name}}! Бронь {{ bookingId }}. {{missing}}",
                Map.of("name", "Алиса", "bookingId", "42")
        );

        assertEquals("Здравствуйте, Алиса! Бронь 42. ", result);
    }

    @Test
    void returnsEmptyStringForNullTemplate() {
        assertEquals("", TemplateRenderer.render(null, Map.of()));
    }
}
