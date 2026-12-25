/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 *  org.apache.kafka.clients.consumer.ConsumerRecord
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.kafka.annotation.KafkaListener
 *  org.springframework.stereotype.Component
 *  ru.booking.hotel.notification.kafka.consumer.NotificationEventListener
 *  ru.booking.hotel.notification.service.NotificationDispatchService
 */
package ru.booking.hotel.notification.kafka.consumer;

import lombok.Generated;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import ru.booking.hotel.notification.service.NotificationDispatchService;

@Component
public class NotificationEventListener {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(NotificationEventListener.class);
    private final NotificationDispatchService notificationDispatchService;

    @KafkaListener(topics={"${app.kafka.topics.booking-requested}", "${app.kafka.topics.booking-confirmed}", "${app.kafka.topics.booking-cancelled}", "${app.kafka.topics.booking-checked-out}", "${app.kafka.topics.payment-completed}", "${app.kafka.topics.payment-failed}", "${app.kafka.topics.refund-completed}"}, groupId="${spring.kafka.consumer.group-id}")
    public void onEvent(ConsumerRecord<String, String> record) {
        log.info("\u041f\u043e\u043b\u0443\u0447\u0435\u043d\u043e \u0441\u043e\u0431\u044b\u0442\u0438\u0435: topic={}, key={}, offset={}", new Object[]{record.topic(), record.key(), record.offset()});
        if (record.value() == null || ((String)record.value()).isBlank()) {
            log.warn("\u041f\u0443\u0441\u0442\u043e\u0435 \u0441\u043e\u0431\u044b\u0442\u0438\u0435 \u0432 \u0442\u043e\u043f\u0438\u043a\u0435 {} \u043f\u0440\u043e\u0438\u0433\u043d\u043e\u0440\u0438\u0440\u043e\u0432\u0430\u043d\u043e", record.topic());
            return;
        }
        this.notificationDispatchService.handleEvent(record.topic(), (String)record.value());
    }

    @Generated
    public NotificationEventListener(NotificationDispatchService notificationDispatchService) {
        this.notificationDispatchService = notificationDispatchService;
    }
}


