/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.cache.annotation.Cacheable
 *  org.springframework.stereotype.Service
 *  ru.booking.hotel.notification.api.dto.response.UserContactResponse
 *  ru.booking.hotel.notification.client.UserContactClient
 *  ru.booking.hotel.notification.service.UserContactService
 */
package ru.booking.hotel.notification.service;

import java.util.UUID;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import ru.booking.hotel.notification.api.dto.response.UserContactResponse;
import ru.booking.hotel.notification.client.UserContactClient;

@Service
public class UserContactService {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(UserContactService.class);
    private final UserContactClient userContactClient;

    @Cacheable(value={"userContacts"}, unless="#result == null || #result.phone() == null")
    public UserContactResponse getContact(UUID userId) {
        try {
            return this.userContactClient.getContact(userId);
        }
        catch (Exception ex) {
            log.warn("\u041d\u0435 \u0443\u0434\u0430\u043b\u043e\u0441\u044c \u043f\u043e\u043b\u0443\u0447\u0438\u0442\u044c \u043a\u043e\u043d\u0442\u0430\u043a\u0442 \u043f\u043e\u043b\u044c\u0437\u043e\u0432\u0430\u0442\u0435\u043b\u044f userId={}", userId, ex);
            return new UserContactResponse(userId, null, null);
        }
    }

    @Generated
    public UserContactService(UserContactClient userContactClient) {
        this.userContactClient = userContactClient;
    }
}


