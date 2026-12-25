package ru.booking.hotel.notification.client;

import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Recover;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Component;

import ru.booking.hotel.notification.client.sms.SmsProviderClient;
import ru.booking.hotel.notification.client.voice.VoiceProviderClient;
import ru.booking.hotel.notification.entity.NotificationChannel;
import ru.booking.hotel.notification.exception.NotificationSendException;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;

@Component
@RequiredArgsConstructor
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class NotificationSender {

    SmsProviderClient smsProviderClient;
    VoiceProviderClient voiceProviderClient;

    @Retryable(
            retryFor = Exception.class,
            maxAttemptsExpression = "${app.notification.max-attempts:3}",
            backoff = @Backoff(delayExpression = "${app.notification.retry-delay-ms:500}")
    )
    public String send(NotificationChannel channel, String recipient, String message) {
        return switch (channel) {
            case SMS -> smsProviderClient.send(recipient, message);
            case VOICE -> voiceProviderClient.initiateCall(recipient, message);
        };
    }

    @Recover
    public String recover(
            Exception exception,
            NotificationChannel channel,
            String recipient,
            String message) {
        log.error("РќРµ СѓРґР°Р»РѕСЃСЊ РѕС‚РїСЂР°РІРёС‚СЊ {} РЅР° {}", channel, recipient, exception);
        throw new NotificationSendException(
                "РќРµ СѓРґР°Р»РѕСЃСЊ РѕС‚РїСЂР°РІРёС‚СЊ СѓРІРµРґРѕРјР»РµРЅРёРµ С‡РµСЂРµР· " + channel,
                exception
        );
    }
}

