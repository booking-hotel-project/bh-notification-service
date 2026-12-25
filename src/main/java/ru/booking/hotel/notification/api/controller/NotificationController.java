/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  io.swagger.v3.oas.annotations.Operation
 *  io.swagger.v3.oas.annotations.tags.Tag
 *  jakarta.validation.Valid
 *  lombok.Generated
 *  org.springframework.http.HttpStatus
 *  org.springframework.http.HttpStatusCode
 *  org.springframework.http.ResponseEntity
 *  org.springframework.web.bind.annotation.GetMapping
 *  org.springframework.web.bind.annotation.PostMapping
 *  org.springframework.web.bind.annotation.RequestBody
 *  org.springframework.web.bind.annotation.RequestMapping
 *  org.springframework.web.bind.annotation.RequestParam
 *  org.springframework.web.bind.annotation.RestController
 *  ru.booking.hotel.notification.api.controller.NotificationController
 *  ru.booking.hotel.notification.api.dto.request.ManualNotificationRequest
 *  ru.booking.hotel.notification.api.dto.response.NotificationLogResponse
 *  ru.booking.hotel.notification.entity.NotificationLogStatus
 *  ru.booking.hotel.notification.service.NotificationDispatchService
 */
package ru.booking.hotel.notification.api.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import lombok.Generated;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ru.booking.hotel.notification.api.dto.request.ManualNotificationRequest;
import ru.booking.hotel.notification.api.dto.response.NotificationLogResponse;
import ru.booking.hotel.notification.entity.NotificationLogStatus;
import ru.booking.hotel.notification.service.NotificationDispatchService;

@RestController
@RequestMapping(value={"/api/v1/notification"})
@Tag(name="Notifications", description="\u0420\u0443\u0447\u043d\u0430\u044f \u043e\u0442\u043f\u0440\u0430\u0432\u043a\u0430 \u0438 \u0436\u0443\u0440\u043d\u0430\u043b \u0443\u0432\u0435\u0434\u043e\u043c\u043b\u0435\u043d\u0438\u0439")
public class NotificationController {
    private final NotificationDispatchService notificationDispatchService;

    @PostMapping(value={"/notifications"})
    @Operation(summary="\u041e\u0442\u043f\u0440\u0430\u0432\u0438\u0442\u044c \u0443\u0432\u0435\u0434\u043e\u043c\u043b\u0435\u043d\u0438\u0435 \u0432\u0440\u0443\u0447\u043d\u0443\u044e")
    public ResponseEntity<NotificationLogResponse> send(@Valid @RequestBody ManualNotificationRequest request) {
        return ResponseEntity.status((HttpStatusCode)HttpStatus.CREATED).body(this.notificationDispatchService.sendManual(request));
    }

    @GetMapping(value={"/logs"})
    @Operation(summary="\u0416\u0443\u0440\u043d\u0430\u043b \u0443\u0432\u0435\u0434\u043e\u043c\u043b\u0435\u043d\u0438\u0439")
    public ResponseEntity<List<NotificationLogResponse>> getLogs(@RequestParam(name="userId", required=false) UUID userId, @RequestParam(name="status", required=false) NotificationLogStatus status) {
        return ResponseEntity.ok(this.notificationDispatchService.getLogs(userId, status));
    }

    @Generated
    public NotificationController(NotificationDispatchService notificationDispatchService) {
        this.notificationDispatchService = notificationDispatchService;
    }
}


