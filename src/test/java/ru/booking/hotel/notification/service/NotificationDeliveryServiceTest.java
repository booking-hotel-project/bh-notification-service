package ru.booking.hotel.notification.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ru.booking.hotel.notification.client.NotificationSender;
import ru.booking.hotel.notification.entity.NotificationChannel;
import ru.booking.hotel.notification.entity.NotificationLog;
import ru.booking.hotel.notification.entity.NotificationLogStatus;
import ru.booking.hotel.notification.exception.NotificationSendException;
import ru.booking.hotel.notification.repository.NotificationLogRepository;

@ExtendWith(MockitoExtension.class)
class NotificationDeliveryServiceTest {

    @Mock
    NotificationSender notificationSender;

    @Mock
    NotificationLogRepository notificationLogRepository;

    NotificationDeliveryService service;

    @BeforeEach
    void setUp() {
        service = new NotificationDeliveryService(notificationSender, notificationLogRepository);
    }

    @Test
    void marksLogAsSentWhenProviderReturnsReference() {
        NotificationLog log = pendingLog();
        when(notificationSender.send(NotificationChannel.SMS, "+79990000001", "Текст"))
                .thenReturn("mock-sms-1");
        when(notificationLogRepository.save(any(NotificationLog.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        NotificationLog result = service.deliver(log);

        assertEquals(NotificationLogStatus.SENT, result.getStatus());
        assertEquals("mock-sms-1", result.getProviderRef());
        assertEquals(1, result.getAttempt());
        assertNotNull(result.getSentAt());
    }

    @Test
    void marksLogAsFailedWhenProviderFails() {
        NotificationLog log = pendingLog();
        when(notificationSender.send(NotificationChannel.SMS, "+79990000001", "Текст"))
                .thenThrow(new NotificationSendException("provider down", new RuntimeException()));
        when(notificationLogRepository.save(any(NotificationLog.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        NotificationLog result = service.deliver(log);

        assertEquals(NotificationLogStatus.FAILED, result.getStatus());
        assertEquals("provider down", result.getErrorMessage());
        assertEquals(1, result.getAttempt());
    }

    @Test
    void doesNotSendAlreadyProcessedLog() {
        NotificationLog log = pendingLog();
        log.setStatus(NotificationLogStatus.SENT);

        service.deliver(log);

        verify(notificationSender, never()).send(any(), any(), any());
        verify(notificationLogRepository, never()).save(any());
    }

    private NotificationLog pendingLog() {
        return NotificationLog.builder()
                .eventId(UUID.randomUUID())
                .eventType("booking.confirmed")
                .userId(UUID.randomUUID())
                .channel(NotificationChannel.SMS)
                .status(NotificationLogStatus.PENDING)
                .recipient("+79990000001")
                .messageBody("Текст")
                .attempt(0)
                .build();
    }
}
