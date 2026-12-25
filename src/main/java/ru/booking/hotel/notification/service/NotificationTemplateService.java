/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.stereotype.Service
 *  org.springframework.transaction.annotation.Transactional
 *  ru.booking.hotel.notification.api.dto.request.NotificationTemplateRequest
 *  ru.booking.hotel.notification.api.dto.response.NotificationTemplateResponse
 *  ru.booking.hotel.notification.entity.NotificationTemplate
 *  ru.booking.hotel.notification.exception.NotificationConflictException
 *  ru.booking.hotel.notification.exception.NotificationNotFoundException
 *  ru.booking.hotel.notification.repository.NotificationTemplateRepository
 *  ru.booking.hotel.notification.service.NotificationTemplateService
 */
package ru.booking.hotel.notification.service;

import java.util.List;
import java.util.UUID;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.safoev.audit.aop.Audit;
import ru.safoev.audit.aop.AuditDetail;
import ru.booking.hotel.notification.api.dto.request.NotificationTemplateRequest;
import ru.booking.hotel.notification.api.dto.response.NotificationTemplateResponse;
import ru.booking.hotel.notification.entity.NotificationTemplate;
import ru.booking.hotel.notification.exception.NotificationConflictException;
import ru.booking.hotel.notification.exception.NotificationNotFoundException;
import ru.booking.hotel.notification.repository.NotificationTemplateRepository;

@Service
public class NotificationTemplateService {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(NotificationTemplateService.class);
    private final NotificationTemplateRepository notificationTemplateRepository;

    @Transactional(readOnly=true)
    public List<NotificationTemplateResponse> getAll() {
        return this.notificationTemplateRepository.findAll().stream().map(arg_0 -> this.toResponse(arg_0)).toList();
    }

    @Transactional(readOnly=true)
    public NotificationTemplateResponse getById(UUID id) {
        return this.toResponse(this.findById(id));
    }

    @Audit(
            eventType = "NOTIFICATION_TEMPLATE_CREATED",
            targetId = "#result.id",
            details = {
                    @AuditDetail(key = "eventType", value = "#request.eventType"),
                    @AuditDetail(key = "channel", value = "#request.channel")
            }
    )
    @Transactional
    public NotificationTemplateResponse create(NotificationTemplateRequest request) {
        if (this.notificationTemplateRepository.existsByEventTypeAndChannel(request.eventType(), request.channel())) {
            throw new NotificationConflictException("\u0428\u0430\u0431\u043b\u043e\u043d \u0434\u043b\u044f \u0441\u043e\u0431\u044b\u0442\u0438\u044f " + request.eventType() + " \u0438 \u043a\u0430\u043d\u0430\u043b\u0430 " + String.valueOf(request.channel()) + " \u0443\u0436\u0435 \u0441\u0443\u0449\u0435\u0441\u0442\u0432\u0443\u0435\u0442");
        }
        NotificationTemplate template = NotificationTemplate.builder().eventType(request.eventType()).channel(request.channel()).templateBody(request.templateBody()).build();
        NotificationTemplate saved = (NotificationTemplate)this.notificationTemplateRepository.save(template);
        log.info("\u0428\u0430\u0431\u043b\u043e\u043d \u0441\u043e\u0437\u0434\u0430\u043d: id={}, eventType={}, channel={}", new Object[]{saved.getId(), saved.getEventType(), saved.getChannel()});
        return this.toResponse(saved);
    }

    @Audit(
            eventType = "NOTIFICATION_TEMPLATE_UPDATED",
            targetId = "#id",
            details = {
                    @AuditDetail(key = "eventType", value = "#request.eventType"),
                    @AuditDetail(key = "channel", value = "#request.channel")
            }
    )
    @Transactional
    public NotificationTemplateResponse update(UUID id, NotificationTemplateRequest request) {
        NotificationTemplate template = this.findById(id);
        if (this.notificationTemplateRepository.existsByEventTypeAndChannelAndIdNot(request.eventType(), request.channel(), id)) {
            throw new NotificationConflictException("\u0428\u0430\u0431\u043b\u043e\u043d \u0434\u043b\u044f \u0441\u043e\u0431\u044b\u0442\u0438\u044f " + request.eventType() + " \u0438 \u043a\u0430\u043d\u0430\u043b\u0430 " + String.valueOf(request.channel()) + " \u0443\u0436\u0435 \u0441\u0443\u0449\u0435\u0441\u0442\u0432\u0443\u0435\u0442");
        }
        template.setEventType(request.eventType());
        template.setChannel(request.channel());
        template.setTemplateBody(request.templateBody());
        NotificationTemplate saved = (NotificationTemplate)this.notificationTemplateRepository.save(template);
        log.info("\u0428\u0430\u0431\u043b\u043e\u043d \u043e\u0431\u043d\u043e\u0432\u043b\u0451\u043d: id={}, eventType={}, channel={}", new Object[]{saved.getId(), saved.getEventType(), saved.getChannel()});
        return this.toResponse(saved);
    }

    @Audit(
            eventType = "NOTIFICATION_TEMPLATE_DELETED",
            targetId = "#id"
    )
    @Transactional
    public void delete(UUID id) {
        NotificationTemplate template = this.findById(id);
        this.notificationTemplateRepository.delete(template);
        log.info("\u0428\u0430\u0431\u043b\u043e\u043d \u0443\u0434\u0430\u043b\u0451\u043d: id={}", id);
    }

    private NotificationTemplate findById(UUID id) {
        return (NotificationTemplate)this.notificationTemplateRepository.findById(id).orElseThrow(() -> new NotificationNotFoundException("\u0428\u0430\u0431\u043b\u043e\u043d \u0443\u0432\u0435\u0434\u043e\u043c\u043b\u0435\u043d\u0438\u044f \u0441 id=" + String.valueOf(id) + " \u043d\u0435 \u043d\u0430\u0439\u0434\u0435\u043d"));
    }

    private NotificationTemplateResponse toResponse(NotificationTemplate template) {
        return new NotificationTemplateResponse(template.getId(), template.getEventType(), template.getChannel(), template.getTemplateBody());
    }

    @Generated
    public NotificationTemplateService(NotificationTemplateRepository notificationTemplateRepository) {
        this.notificationTemplateRepository = notificationTemplateRepository;
    }
}


