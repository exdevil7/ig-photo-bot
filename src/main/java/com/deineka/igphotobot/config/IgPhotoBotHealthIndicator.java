package com.deineka.igphotobot.config;

import com.deineka.igphotobot.client.TelegramClient;
import org.springframework.boot.health.contributor.Health;
import org.springframework.boot.health.contributor.HealthIndicator;
import org.springframework.stereotype.Component;

@Component
public class IgPhotoBotHealthIndicator implements HealthIndicator {

    private final TelegramClient telegramClient;

    public IgPhotoBotHealthIndicator(TelegramClient telegramClient) {
        this.telegramClient = telegramClient;
    }

    @Override
    public Health health() {
        try {
            // This calls the Telegram API to get bot info
            // If the token is invalid or network is down, this throws an exception
            var me = telegramClient.getMe();
            if (me != null && me.getUserName() != null) {
                return Health.up()
                        .withDetail("botName", me.getUserName())
                        .withDetail("status", "Connected to Telegram")
                        .build();
            }
            return Health.down().withDetail("reason", "Received null response from Telegram").build();
        } catch (Exception e) {
            return Health.down(e)
                    .withDetail("reason", "Failed to connect to Telegram API")
                    .build();
        }
    }
}
