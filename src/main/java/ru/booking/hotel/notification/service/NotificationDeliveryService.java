/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.stereotype.Service
 *  ru.booking.hotel.notification.client.NotificationSender
 *  ru.booking.hotel.notification.entity.NotificationLog
 *  ru.booking.hotel.notification.entity.NotificationLogStatus
 *  ru.booking.hotel.notification.exception.NotificationSendException
 *  ru.booking.hotel.notification.repository.NotificationLogRepository
 *  ru.booking.hotel.notification.service.NotificationDeliveryService
 */
package ru.booking.hotel.notification.service;

import java.time.OffsetDateTime;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import ru.safoev.audit.aop.Audit;
import ru.safoev.audit.aop.AuditDetail;
import ru.booking.hotel.notification.client.NotificationSender;
import ru.booking.hotel.notification.entity.NotificationLog;
import ru.booking.hotel.notification.entity.NotificationLogStatus;
import ru.booking.hotel.notification.exception.NotificationSendException;
import ru.booking.hotel.notification.repository.NotificationLogRepository;

@Service
public class NotificationDeliveryService {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(NotificationDeliveryService.class);
    private final NotificationSender notificationSender;
    private final NotificationLogRepository notificationLogRepository;

    @Audit(
            eventType = "NOTIFICATION_DELIVERED",
            targetId = "#notificationLog.id",
            details = {
                    @AuditDetail(key = "eventType", value = "#notificationLog.eventType"),
                    @AuditDetail(key = "channel", value = "#notificationLog.channel"),
                    @AuditDetail(key = "status", value = "#result.status"),
                    @AuditDetail(key = "attempt", value = "#result.attempt")
            }
    )
    public NotificationLog deliver(NotificationLog notificationLog) {
        if (notificationLog.getStatus() != NotificationLogStatus.PENDING) {
            return notificationLog;
        }
        if (notificationLog.getRecipient() == null || notificationLog.getRecipient().isBlank()) {
            return this.markFailed(notificationLog, "\u041d\u0435 \u0443\u0434\u0430\u043b\u043e\u0441\u044c \u043e\u043f\u0440\u0435\u0434\u0435\u043b\u0438\u0442\u044c \u043f\u043e\u043b\u0443\u0447\u0430\u0442\u0435\u043b\u044f");
        }
        try {
            String providerRef = this.notificationSender.send(notificationLog.getChannel(), notificationLog.getRecipient(), notificationLog.getMessageBody());
            notificationLog.setProviderRef(providerRef);
            notificationLog.setStatus(NotificationLogStatus.SENT);
            notificationLog.setErrorMessage(null);
            notificationLog.setAttempt(notificationLog.getAttempt() + 1);
            notificationLog.setSentAt(OffsetDateTime.now());
            this.notificationLogRepository.save(notificationLog);
            log.info("\u0423\u0432\u0435\u0434\u043e\u043c\u043b\u0435\u043d\u0438\u0435 \u043e\u0442\u043f\u0440\u0430\u0432\u043b\u0435\u043d\u043e: id={}, channel={}, recipient={}", new Object[]{notificationLog.getId(), notificationLog.getChannel(), notificationLog.getRecipient()});
            return notificationLog;
        }
        catch (NotificationSendException ex) {
            return this.markFailed(notificationLog, ex.getMessage());
        }
    }

    private NotificationLog markFailed(NotificationLog notificationLog, String errorMessage) {
        notificationLog.setStatus(NotificationLogStatus.FAILED);
        notificationLog.setErrorMessage(errorMessage);
        notificationLog.setAttempt(notificationLog.getAttempt() + 1);
        notificationLog.setSentAt(OffsetDateTime.now());
        this.notificationLogRepository.save(notificationLog);
        log.warn("\u0423\u0432\u0435\u0434\u043e\u043c\u043b\u0435\u043d\u0438\u0435 \u043d\u0435 \u043e\u0442\u043f\u0440\u0430\u0432\u043b\u0435\u043d\u043e: id={}, channel={}, error={}", new Object[]{notificationLog.getId(), notificationLog.getChannel(), errorMessage});
        return notificationLog;
    }

    @Generated
    public NotificationDeliveryService(NotificationSender notificationSender, NotificationLogRepository notificationLogRepository) {
        this.notificationSender = notificationSender;
        this.notificationLogRepository = notificationLogRepository;
    }
}


