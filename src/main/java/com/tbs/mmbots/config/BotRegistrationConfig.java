package com.tbs.mmbots.config;

import com.tbs.mmbots.bots.HelloBot;
import jakarta.annotation.PreDestroy;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.telegram.telegrambots.longpolling.TelegramBotsLongPollingApplication;
import org.telegram.telegrambots.webhook.starter.SpringTelegramWebhookBot;

@Configuration
@EnableConfigurationProperties(HelloBotProperties.class)
public class BotRegistrationConfig implements CommandLineRunner {

    private final HelloBot helloBot;
    private final HelloBotProperties properties;
    private TelegramBotsLongPollingApplication longPollingApp;

    public BotRegistrationConfig(HelloBot helloBot, HelloBotProperties properties) {
        this.helloBot = helloBot;
        this.properties = properties;
    }

    @PreDestroy
    public void shutdown() throws Exception {
        if (longPollingApp != null) {
            longPollingApp.close();
        }
    }

    @Override
    public void run(String... args) throws Exception {
        if ("polling".equalsIgnoreCase(properties.getMode())) {
            helloBot.runDeleteWebhook();
            longPollingApp = new TelegramBotsLongPollingApplication();
            longPollingApp.registerBot(helloBot.getToken(), helloBot);
        } else if (!"webhook".equalsIgnoreCase(properties.getMode())) {
            throw new IllegalArgumentException("telegram.bot.mode must be 'polling' or 'webhook'");
        }
    }

    @Bean
    @ConditionalOnProperty(prefix = "telegram.bot", name = "mode", havingValue = "webhook")
    public SpringTelegramWebhookBot springTelegramWebhookBot() {
        return TelegramWebhookBotFactory.create(helloBot, properties.getWebhookUrl());
    }
}
