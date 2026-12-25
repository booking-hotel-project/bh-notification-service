/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.fasterxml.jackson.core.JsonProcessingException
 *  com.fasterxml.jackson.databind.JsonNode
 *  com.fasterxml.jackson.databind.ObjectMapper
 *  lombok.Generated
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Value
 *  org.springframework.stereotype.Service
 *  ru.booking.hotel.notification.api.dto.request.ManualNotificationRequest
 *  ru.booking.hotel.notification.api.dto.response.NotificationLogResponse
 *  ru.booking.hotel.notification.api.dto.response.UserContactResponse
 *  ru.booking.hotel.notification.entity.NotificationChannel
 *  ru.booking.hotel.notification.entity.NotificationLog
 *  ru.booking.hotel.notification.entity.NotificationLogStatus
 *  ru.booking.hotel.notification.entity.NotificationTemplate
 *  ru.booking.hotel.notification.exception.NotificationConflictException
 *  ru.booking.hotel.notification.exception.NotificationNotFoundException
 *  ru.booking.hotel.notification.repository.NotificationLogRepository
 *  ru.booking.hotel.notification.repository.NotificationTemplateRepository
 *  ru.booking.hotel.notification.service.NotificationDeliveryService
 *  ru.booking.hotel.notification.service.NotificationDispatchService
 *  ru.booking.hotel.notification.service.UserContactService
 *  ru.booking.hotel.notification.util.TemplateRenderer
 */
package ru.booking.hotel.notification.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import ru.safoev.audit.aop.Audit;
import ru.safoev.audit.aop.AuditDetail;
import ru.booking.hotel.notification.api.dto.request.ManualNotificationRequest;
import ru.booking.hotel.notification.api.dto.response.NotificationLogResponse;
import ru.booking.hotel.notification.api.dto.response.UserContactResponse;
import ru.booking.hotel.notification.entity.NotificationChannel;
import ru.booking.hotel.notification.entity.NotificationLog;
import ru.booking.hotel.notification.entity.NotificationLogStatus;
import ru.booking.hotel.notification.entity.NotificationTemplate;
import ru.booking.hotel.notification.exception.NotificationConflictException;
import ru.booking.hotel.notification.exception.NotificationNotFoundException;
import ru.booking.hotel.notification.repository.NotificationLogRepository;
import ru.booking.hotel.notification.repository.NotificationTemplateRepository;
import ru.booking.hotel.notification.service.NotificationDeliveryService;
import ru.booking.hotel.notification.service.UserContactService;
import ru.booking.hotel.notification.util.TemplateRenderer;

@Service
public class NotificationDispatchService {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(NotificationDispatchService.class);
    private final ObjectMapper objectMapper;
    private final NotificationTemplateRepository templateRepository;
    private final NotificationLogRepository logRepository;
    private final UserContactService userContactService;
    private final NotificationDeliveryService deliveryService;
    @Value(value="${app.notification.reminder-days-before:1}")
    private int reminderDaysBefore;

    public void handleEvent(String eventType, String payload) {
        try {
            List<NotificationTemplate> templates;
            JsonNode event = this.objectMapper.readTree(payload);
            UUID eventId = this.uuid(event, "eventId");
            UUID userId = this.uuid(event, "userId");
            if (eventId == null || userId == null) {
                log.warn("\u0421\u043e\u0431\u044b\u0442\u0438\u0435 {} \u0431\u0435\u0437 eventId/userId \u043f\u0440\u043e\u0438\u0433\u043d\u043e\u0440\u0438\u0440\u043e\u0432\u0430\u043d\u043e", eventType);
                return;
            }
            UserContactResponse contact = this.userContactService.getContact(userId);
            String recipient = this.firstNonBlank(this.text(event, "phone"), contact == null ? null : contact.phone());
            Map<String, String> params = this.toParams(event);
            if (contact != null && contact.name() != null) {
                params.put("name", contact.name());
            }
            if ((templates = this.templateRepository.findAllByEventType(eventType)).isEmpty()) {
                log.warn("\u041d\u0435\u0442 \u0448\u0430\u0431\u043b\u043e\u043d\u043e\u0432 \u0434\u043b\u044f \u0441\u043e\u0431\u044b\u0442\u0438\u044f {}", eventType);
                return;
            }
            for (NotificationTemplate template : templates) {
                if (this.logRepository.existsByEventIdAndChannel(eventId, template.getChannel())) {
                    log.info("\u0421\u043e\u0431\u044b\u0442\u0438\u0435 {} \u0443\u0436\u0435 \u043e\u0431\u0440\u0430\u0431\u043e\u0442\u0430\u043d\u043e \u0434\u043b\u044f \u043a\u0430\u043d\u0430\u043b\u0430 {} \u0438 eventId={}", new Object[]{eventType, template.getChannel(), eventId});
                    continue;
                }
                this.dispatch(eventType, eventId, userId, recipient, params, template);
            }
        }
        catch (JsonProcessingException ex) {
            log.error("\u041d\u0435\u043a\u043e\u0440\u0440\u0435\u043a\u0442\u043d\u044b\u0439 JSON \u0441\u043e\u0431\u044b\u0442\u0438\u044f {}", eventType, ex);
        }
        catch (Exception ex) {
            log.error("\u041e\u0448\u0438\u0431\u043a\u0430 \u043e\u0431\u0440\u0430\u0431\u043e\u0442\u043a\u0438 \u0441\u043e\u0431\u044b\u0442\u0438\u044f {}", eventType, ex);
            throw ex;
        }
    }

    @Audit(
            eventType = "NOTIFICATION_MANUAL_SENT",
            targetId = "#result.id",
            details = {
                    @AuditDetail(key = "userId", value = "#request.userId"),
                    @AuditDetail(key = "eventType", value = "#request.eventType"),
                    @AuditDetail(key = "channel", value = "#request.channel")
            }
    )
    public NotificationLogResponse sendManual(ManualNotificationRequest request) {
        LinkedHashMap<String, String> params;
        if (request == null || request.userId() == null) {
            throw new NotificationConflictException("userId \u043e\u0431\u044f\u0437\u0430\u0442\u0435\u043b\u0435\u043d");
        }
        UserContactResponse contact = this.userContactService.getContact(request.userId());
        String recipient = this.firstNonBlank(request.phone(), contact == null ? null : contact.phone());
        if (recipient == null) {
            throw new NotificationConflictException("\u041d\u0435 \u0443\u0434\u0430\u043b\u043e\u0441\u044c \u043e\u043f\u0440\u0435\u0434\u0435\u043b\u0438\u0442\u044c \u043d\u043e\u043c\u0435\u0440 \u0442\u0435\u043b\u0435\u0444\u043e\u043d\u0430 \u0434\u043b\u044f userId=" + String.valueOf(request.userId()));
        }
        NotificationTemplate template = (NotificationTemplate)this.templateRepository.findByEventTypeAndChannel(request.eventType(), request.channel()).orElseThrow(() -> new NotificationNotFoundException("\u0428\u0430\u0431\u043b\u043e\u043d \u0434\u043b\u044f \u0441\u043e\u0431\u044b\u0442\u0438\u044f " + request.eventType() + " \u0438 \u043a\u0430\u043d\u0430\u043b\u0430 " + String.valueOf(request.channel()) + " \u043d\u0435 \u043d\u0430\u0439\u0434\u0435\u043d"));
        LinkedHashMap<String, String> linkedHashMap = params = request.params() == null ? new LinkedHashMap<String, String>() : new LinkedHashMap(request.params());
        if (contact != null && contact.name() != null) {
            params.put("name", contact.name());
        }
        OffsetDateTime now = OffsetDateTime.now();
        OffsetDateTime scheduledAt = request.scheduledAt() == null ? now : request.scheduledAt();
        NotificationLog notificationLog = NotificationLog.builder().eventId(UUID.randomUUID()).eventType(request.eventType()).userId(request.userId()).channel(template.getChannel()).status(NotificationLogStatus.PENDING).recipient(recipient).messageBody(TemplateRenderer.render((String)template.getTemplateBody(), params)).attempt(0).scheduledAt(scheduledAt).build();
        notificationLog = (NotificationLog)this.logRepository.save(notificationLog);
        if (!scheduledAt.isAfter(now)) {
            notificationLog = this.deliveryService.deliver(notificationLog);
        }
        return this.toResponse(notificationLog);
    }

    public List<NotificationLogResponse> getLogs(UUID userId, NotificationLogStatus status) {
        List<NotificationLog> logs = userId != null && status != null ? this.logRepository.findByUserIdAndStatusOrderBySentAtDesc(userId, status) : (userId != null ? this.logRepository.findByUserIdOrderBySentAtDesc(userId) : (status != null ? this.logRepository.findByStatus(status) : this.logRepository.findAll()));
        return logs.stream().map(arg_0 -> this.toResponse(arg_0)).toList();
    }

    private void dispatch(String eventType, UUID eventId, UUID userId, String recipient, Map<String, String> params, NotificationTemplate template) {
        OffsetDateTime now = OffsetDateTime.now();
        OffsetDateTime scheduledAt = this.resolveScheduledAt(eventType, template.getChannel(), params, now);
        NotificationLog notificationLog = NotificationLog.builder().eventId(eventId).eventType(eventType).userId(userId).channel(template.getChannel()).status(NotificationLogStatus.PENDING).recipient(recipient).messageBody(TemplateRenderer.render((String)template.getTemplateBody(), params)).attempt(0).scheduledAt(scheduledAt).build();
        notificationLog = (NotificationLog)this.logRepository.save(notificationLog);
        if (recipient == null || !scheduledAt.isAfter(now)) {
            this.deliveryService.deliver(notificationLog);
        } else {
            log.info("\u0423\u0432\u0435\u0434\u043e\u043c\u043b\u0435\u043d\u0438\u0435 \u0437\u0430\u043f\u043b\u0430\u043d\u0438\u0440\u043e\u0432\u0430\u043d\u043e: id={}, eventType={}, channel={}, scheduledAt={}", new Object[]{notificationLog.getId(), eventType, template.getChannel(), scheduledAt});
        }
    }

    private OffsetDateTime resolveScheduledAt(String eventType, NotificationChannel channel, Map<String, String> params, OffsetDateTime now) {
        String checkIn;
        if (channel == NotificationChannel.VOICE && "booking.confirmed".equals(eventType) && (checkIn = params.get("checkIn")) != null && !checkIn.isBlank()) {
            try {
                LocalDate date = LocalDate.parse(checkIn);
                OffsetDateTime reminder = OffsetDateTime.of(date.minusDays(this.reminderDaysBefore), LocalTime.of(10, 0), ZoneOffset.UTC);
                return reminder.isAfter(now) ? reminder : now;
            }
            catch (Exception ex) {
                log.warn("\u041d\u0435 \u0443\u0434\u0430\u043b\u043e\u0441\u044c \u0432\u044b\u0447\u0438\u0441\u043b\u0438\u0442\u044c \u0432\u0440\u0435\u043c\u044f \u043d\u0430\u043f\u043e\u043c\u0438\u043d\u0430\u043d\u0438\u044f \u0434\u043b\u044f checkIn={}", checkIn);
            }
        }
        return now;
    }

    private Map<String, String> toParams(JsonNode event) {
        LinkedHashMap<String, String> params = new LinkedHashMap<String, String>();
        event.fields().forEachRemaining(entry -> {
            JsonNode value = (JsonNode)entry.getValue();
            if (value == null || value.isNull()) {
                params.put((String)entry.getKey(), "");
            } else if (value.isValueNode()) {
                params.put((String)entry.getKey(), value.asText());
            } else {
                params.put((String)entry.getKey(), value.toString());
            }
        });
        return params;
    }

    private UUID uuid(JsonNode node, String field) {
        String value = this.text(node, field);
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return UUID.fromString(value);
        }
        catch (IllegalArgumentException ex) {
            return null;
        }
    }

    private String text(JsonNode node, String field) {
        return node.hasNonNull(field) ? node.get(field).asText() : null;
    }

    private String firstNonBlank(String first, String second) {
        if (first != null && !first.isBlank()) {
            return first;
        }
        return second != null && !second.isBlank() ? second : null;
    }

    private NotificationLogResponse toResponse(NotificationLog notificationLog) {
        return new NotificationLogResponse(notificationLog.getId(), notificationLog.getEventId(), notificationLog.getEventType(), notificationLog.getUserId(), notificationLog.getChannel(), notificationLog.getStatus(), notificationLog.getRecipient(), notificationLog.getMessageBody(), notificationLog.getProviderRef(), notificationLog.getErrorMessage(), notificationLog.getAttempt(), notificationLog.getScheduledAt(), notificationLog.getSentAt());
    }

    @Generated
    public NotificationDispatchService(ObjectMapper objectMapper, NotificationTemplateRepository templateRepository, NotificationLogRepository logRepository, UserContactService userContactService, NotificationDeliveryService deliveryService) {
        this.objectMapper = objectMapper;
        this.templateRepository = templateRepository;
        this.logRepository = logRepository;
        this.userContactService = userContactService;
        this.deliveryService = deliveryService;
    }
}


