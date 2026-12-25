/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.springframework.cloud.openfeign.FeignClient
 *  org.springframework.web.bind.annotation.GetMapping
 *  org.springframework.web.bind.annotation.PathVariable
 *  ru.booking.hotel.notification.api.dto.response.UserContactResponse
 *  ru.booking.hotel.notification.client.UserContactClient
 */
package ru.booking.hotel.notification.client;

import java.util.UUID;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import ru.booking.hotel.notification.api.dto.response.UserContactResponse;

@FeignClient(name="bh-user-service", url="${app.clients.user-service-url:http://localhost:8081}")
public interface UserContactClient {
    @GetMapping(value={"/api/v1/user/users/{userId}/contact"})
    public UserContactResponse getContact(@PathVariable(value="userId") UUID var1);
}


