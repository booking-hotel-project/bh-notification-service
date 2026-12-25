/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
 *  org.springframework.stereotype.Component
 *  ru.booking.hotel.notification.client.voice.MockVoiceProviderClient
 *  ru.booking.hotel.notification.client.voice.VoiceProviderClient
 */
package ru.booking.hotel.notification.client.voice;

import java.util.UUID;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import ru.booking.hotel.notification.client.voice.VoiceProviderClient;

@Component
@ConditionalOnProperty(name={"app.notification.provider"}, havingValue="mock", matchIfMissing=true)
public class MockVoiceProviderClient
implements VoiceProviderClient {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(MockVoiceProviderClient.class);

    public String initiateCall(String phone, String message) {
        String providerRef = "mock-voice-" + String.valueOf(UUID.randomUUID());
        log.info("Mock Voice: phone={}, providerRef={}, message={}", new Object[]{phone, providerRef, message});
        return providerRef;
    }
}


