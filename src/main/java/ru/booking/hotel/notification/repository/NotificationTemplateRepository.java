/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.springframework.data.jpa.repository.JpaRepository
 *  ru.booking.hotel.notification.entity.NotificationChannel
 *  ru.booking.hotel.notification.entity.NotificationTemplate
 *  ru.booking.hotel.notification.repository.NotificationTemplateRepository
 */
package ru.booking.hotel.notification.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.booking.hotel.notification.entity.NotificationChannel;
import ru.booking.hotel.notification.entity.NotificationTemplate;

public interface NotificationTemplateRepository
extends JpaRepository<NotificationTemplate, UUID> {
    public List<NotificationTemplate> findAllByEventType(String var1);

    public Optional<NotificationTemplate> findByEventTypeAndChannel(String var1, NotificationChannel var2);

    public boolean existsByEventTypeAndChannel(String var1, NotificationChannel var2);

    public boolean existsByEventTypeAndChannelAndIdNot(String var1, NotificationChannel var2, UUID var3);
}


