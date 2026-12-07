package com.tbs.mmbots.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "telegram.bot")
@Getter
@Setter
public class HelloBotProperties {

    private final String token;
    private final String userName;
    private final long craterId;
    private long quietMs;
    private final String webhookUrl;
    private final String mode;

    public HelloBotProperties(String token, String userName, long craterId, long quietMs,
                              String webhookUrl, String mode) {
        this.token = token;
        this.userName = userName;
        this.craterId = craterId;
        this.quietMs = quietMs;
        this.webhookUrl = webhookUrl;
        this.mode = mode;
    }
}
