/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.scheduling.annotation.Scheduled
 *  org.springframework.stereotype.Component
 *  ru.booking.hotel.notification.entity.NotificationLogStatus
 *  ru.booking.hotel.notification.repository.NotificationLogRepository
 *  ru.booking.hotel.notification.scheduler.NotificationScheduler
 *  ru.booking.hotel.notification.service.NotificationDeliveryService
 */
package ru.booking.hotel.notification.scheduler;

import java.time.OffsetDateTime;
import java.util.List;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import ru.booking.hotel.notification.entity.NotificationLogStatus;
import ru.booking.hotel.notification.repository.NotificationLogRepository;
import ru.booking.hotel.notification.service.NotificationDeliveryService;

@Component
public class NotificationScheduler {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(NotificationScheduler.class);
    private final NotificationLogRepository notificationLogRepository;
    private final NotificationDeliveryService notificationDeliveryService;

    @Scheduled(fixedDelayString="${app.notification.scheduler-delay-ms:30000}")
    public void sendScheduledNotifications() {
        OffsetDateTime now = OffsetDateTime.now();
        List<ru.booking.hotel.notification.entity.NotificationLog> logs = this.notificationLogRepository.findByStatusAndScheduledAtLessThanEqualOrderByScheduledAtAsc(NotificationLogStatus.PENDING, now);
        if (logs.isEmpty()) {
            return;
        }
        log.info("\u041d\u0430\u0439\u0434\u0435\u043d\u043e \u0437\u0430\u043f\u043b\u0430\u043d\u0438\u0440\u043e\u0432\u0430\u043d\u043d\u044b\u0445 \u0443\u0432\u0435\u0434\u043e\u043c\u043b\u0435\u043d\u0438\u0439: {}", logs.size());
        logs.forEach(arg_0 -> ((NotificationDeliveryService)this.notificationDeliveryService).deliver(arg_0));
    }

    @Generated
    public NotificationScheduler(NotificationLogRepository notificationLogRepository, NotificationDeliveryService notificationDeliveryService) {
        this.notificationLogRepository = notificationLogRepository;
        this.notificationDeliveryService = notificationDeliveryService;
    }
}


