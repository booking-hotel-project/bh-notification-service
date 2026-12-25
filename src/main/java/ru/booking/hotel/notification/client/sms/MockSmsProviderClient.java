/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
 *  org.springframework.stereotype.Component
 *  ru.booking.hotel.notification.client.sms.MockSmsProviderClient
 *  ru.booking.hotel.notification.client.sms.SmsProviderClient
 */
package ru.booking.hotel.notification.client.sms;

import java.util.UUID;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import ru.booking.hotel.notification.client.sms.SmsProviderClient;

@Component
@ConditionalOnProperty(name={"app.notification.provider"}, havingValue="mock", matchIfMissing=true)
public class MockSmsProviderClient
implements SmsProviderClient {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(MockSmsProviderClient.class);

    public String send(String phone, String message) {
        String providerRef = "mock-sms-" + String.valueOf(UUID.randomUUID());
        log.info("Mock SMS: phone={}, providerRef={}, message={}", new Object[]{phone, providerRef, message});
        return providerRef;
    }
}


