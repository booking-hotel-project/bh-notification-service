/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.springframework.boot.SpringApplication
 *  org.springframework.boot.autoconfigure.SpringBootApplication
 *  org.springframework.cache.annotation.EnableCaching
 *  org.springframework.cloud.openfeign.EnableFeignClients
 *  org.springframework.retry.annotation.EnableRetry
 *  org.springframework.scheduling.annotation.EnableScheduling
 *  ru.booking.hotel.notification.NotificationServiceApplication
 */
package ru.booking.hotel.notification;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.retry.annotation.EnableRetry;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableFeignClients
@EnableCaching
@EnableScheduling
@EnableRetry
public class NotificationServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(NotificationServiceApplication.class, (String[])args);
    }
}


