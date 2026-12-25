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
 *  org.springframework.web.bind.annotation.DeleteMapping
 *  org.springframework.web.bind.annotation.GetMapping
 *  org.springframework.web.bind.annotation.PathVariable
 *  org.springframework.web.bind.annotation.PostMapping
 *  org.springframework.web.bind.annotation.PutMapping
 *  org.springframework.web.bind.annotation.RequestBody
 *  org.springframework.web.bind.annotation.RequestMapping
 *  org.springframework.web.bind.annotation.RestController
 *  ru.booking.hotel.notification.api.controller.NotificationTemplateController
 *  ru.booking.hotel.notification.api.dto.request.NotificationTemplateRequest
 *  ru.booking.hotel.notification.api.dto.response.NotificationTemplateResponse
 *  ru.booking.hotel.notification.service.NotificationTemplateService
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
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.booking.hotel.notification.api.dto.request.NotificationTemplateRequest;
import ru.booking.hotel.notification.api.dto.response.NotificationTemplateResponse;
import ru.booking.hotel.notification.service.NotificationTemplateService;

@RestController
@RequestMapping(value={"/api/v1/notification/templates"})
@Tag(name="Notification Templates", description="\u0428\u0430\u0431\u043b\u043e\u043d\u044b SMS \u0438 voice-\u0443\u0432\u0435\u0434\u043e\u043c\u043b\u0435\u043d\u0438\u0439")
public class NotificationTemplateController {
    private final NotificationTemplateService notificationTemplateService;

    @GetMapping
    @Operation(summary="\u0421\u043f\u0438\u0441\u043e\u043a \u0448\u0430\u0431\u043b\u043e\u043d\u043e\u0432")
    public ResponseEntity<List<NotificationTemplateResponse>> getAll() {
        return ResponseEntity.ok(this.notificationTemplateService.getAll());
    }

    @GetMapping(value={"/{id}"})
    @Operation(summary="\u0428\u0430\u0431\u043b\u043e\u043d \u043f\u043e \u0438\u0434\u0435\u043d\u0442\u0438\u0444\u0438\u043a\u0430\u0442\u043e\u0440\u0443")
    public ResponseEntity<NotificationTemplateResponse> getById(@PathVariable(value="id") UUID id) {
        return ResponseEntity.ok(this.notificationTemplateService.getById(id));
    }

    @PostMapping
    @Operation(summary="\u0421\u043e\u0437\u0434\u0430\u043d\u0438\u0435 \u0448\u0430\u0431\u043b\u043e\u043d\u0430")
    public ResponseEntity<NotificationTemplateResponse> create(@Valid @RequestBody NotificationTemplateRequest request) {
        return ResponseEntity.status((HttpStatusCode)HttpStatus.CREATED).body(this.notificationTemplateService.create(request));
    }

    @PutMapping(value={"/{id}"})
    @Operation(summary="\u041e\u0431\u043d\u043e\u0432\u043b\u0435\u043d\u0438\u0435 \u0448\u0430\u0431\u043b\u043e\u043d\u0430")
    public ResponseEntity<NotificationTemplateResponse> update(@PathVariable(value="id") UUID id, @Valid @RequestBody NotificationTemplateRequest request) {
        return ResponseEntity.ok(this.notificationTemplateService.update(id, request));
    }

    @DeleteMapping(value={"/{id}"})
    @Operation(summary="\u0423\u0434\u0430\u043b\u0435\u043d\u0438\u0435 \u0448\u0430\u0431\u043b\u043e\u043d\u0430")
    public ResponseEntity<Void> delete(@PathVariable(value="id") UUID id) {
        this.notificationTemplateService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @Generated
    public NotificationTemplateController(NotificationTemplateService notificationTemplateService) {
        this.notificationTemplateService = notificationTemplateService;
    }
}


