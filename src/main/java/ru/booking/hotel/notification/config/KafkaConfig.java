/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.apache.kafka.clients.admin.NewTopic
 *  org.springframework.beans.factory.annotation.Value
 *  org.springframework.context.annotation.Bean
 *  org.springframework.context.annotation.Configuration
 *  org.springframework.kafka.annotation.EnableKafka
 *  org.springframework.kafka.config.TopicBuilder
 *  org.springframework.kafka.listener.DefaultErrorHandler
 *  org.springframework.util.backoff.BackOff
 *  org.springframework.util.backoff.FixedBackOff
 *  ru.booking.hotel.notification.config.KafkaConfig
 */
package ru.booking.hotel.notification.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.BackOff;
import org.springframework.util.backoff.FixedBackOff;

@Configuration
@EnableKafka
public class KafkaConfig {
    @Bean
    public NewTopic bookingRequestedTopic(@Value(value="${app.kafka.topics.booking-requested}") String name) {
        return this.topic(name);
    }

    @Bean
    public NewTopic bookingConfirmedTopic(@Value(value="${app.kafka.topics.booking-confirmed}") String name) {
        return this.topic(name);
    }

    @Bean
    public NewTopic bookingCancelledTopic(@Value(value="${app.kafka.topics.booking-cancelled}") String name) {
        return this.topic(name);
    }

    @Bean
    public NewTopic bookingCheckedOutTopic(@Value(value="${app.kafka.topics.booking-checked-out}") String name) {
        return this.topic(name);
    }

    @Bean
    public NewTopic paymentCompletedTopic(@Value(value="${app.kafka.topics.payment-completed}") String name) {
        return this.topic(name);
    }

    @Bean
    public NewTopic paymentFailedTopic(@Value(value="${app.kafka.topics.payment-failed}") String name) {
        return this.topic(name);
    }

    @Bean
    public NewTopic refundCompletedTopic(@Value(value="${app.kafka.topics.refund-completed}") String name) {
        return this.topic(name);
    }

    @Bean
    public DefaultErrorHandler kafkaErrorHandler() {
        return new DefaultErrorHandler((BackOff)new FixedBackOff(1000L, 3L));
    }

    private NewTopic topic(String name) {
        return TopicBuilder.name((String)name).partitions(3).replicas(1).build();
    }
}


