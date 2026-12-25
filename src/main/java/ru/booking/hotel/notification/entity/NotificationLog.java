package ru.booking.hotel.notification.entity;

import java.time.OffsetDateTime;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(
        name = "notification_log",
        uniqueConstraints = @UniqueConstraint(
                name = "uq_notification_log_event_channel",
                columnNames = {"event_id", "channel"}
        )
)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class NotificationLog {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    UUID id;

    @Column(name = "event_id")
    UUID eventId;

    @Column(name = "event_type", length = 100)
    String eventType;

    @Column(name = "user_id", nullable = false)
    UUID userId;

    @Enumerated(EnumType.STRING)
    @Column(name = "channel", nullable = false, length = 20)
    NotificationChannel channel;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    NotificationLogStatus status;

    @Column(name = "recipient", length = 50)
    String recipient;

    @Column(name = "message_body", columnDefinition = "text")
    String messageBody;

    @Column(name = "provider_ref", length = 255)
    String providerRef;

    @Column(name = "error_message", columnDefinition = "text")
    String errorMessage;

    @Builder.Default
    @Column(name = "attempt", nullable = false)
    int attempt = 0;

    @Column(name = "scheduled_at")
    OffsetDateTime scheduledAt;

    @Column(name = "sent_at")
    OffsetDateTime sentAt;
}

