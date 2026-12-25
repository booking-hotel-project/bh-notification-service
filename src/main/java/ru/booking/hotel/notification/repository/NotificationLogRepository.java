/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.springframework.data.jpa.repository.JpaRepository
 *  ru.booking.hotel.notification.entity.NotificationChannel
 *  ru.booking.hotel.notification.entity.NotificationLog
 *  ru.booking.hotel.notification.entity.NotificationLogStatus
 *  ru.booking.hotel.notification.repository.NotificationLogRepository
 */
package ru.booking.hotel.notification.repository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.booking.hotel.notification.entity.NotificationChannel;
import ru.booking.hotel.notification.entity.NotificationLog;
import ru.booking.hotel.notification.entity.NotificationLogStatus;

public interface NotificationLogRepository
extends JpaRepository<NotificationLog, UUID> {
    public Optional<NotificationLog> findByEventIdAndChannel(UUID var1, NotificationChannel var2);

    public boolean existsByEventIdAndChannel(UUID var1, NotificationChannel var2);

    public List<NotificationLog> findByUserIdOrderBySentAtDesc(UUID var1);

    public List<NotificationLog> findByStatus(NotificationLogStatus var1);

    public List<NotificationLog> findByUserIdAndStatusOrderBySentAtDesc(UUID var1, NotificationLogStatus var2);

    public List<NotificationLog> findByStatusAndScheduledAtLessThanEqualOrderByScheduledAtAsc(NotificationLogStatus var1, OffsetDateTime var2);
}


