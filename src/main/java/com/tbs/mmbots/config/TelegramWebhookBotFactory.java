package com.tbs.mmbots.config;

import org.telegram.telegrambots.webhook.TelegramWebhookBot;
import org.telegram.telegrambots.webhook.starter.SpringTelegramWebhookBot;

import java.net.URI;

/**
 * Creates Spring webhook registrations from Telegram's webhook bot contract.
 */
public class TelegramWebhookBotFactory {

    public static SpringTelegramWebhookBot create(TelegramWebhookBot bot, String webhookUrl) {
        URI publicUri = URI.create(webhookUrl);
        if (!"https".equalsIgnoreCase(publicUri.getScheme())) {
            throw new IllegalArgumentException("Webhook URL must be HTTPS");
        }

        return SpringTelegramWebhookBot.builder()
                .botPath(bot.getBotPath().replaceFirst("^/", ""))
                .updateHandler(bot::consumeUpdate)
                .setWebhook(bot::runSetWebhook)
                .deleteWebhook(bot::runDeleteWebhook)
                .build();
    }
}
