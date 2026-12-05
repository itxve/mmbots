package com.tbs.mmbots.bot;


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


    public HelloBotProperties(String token, String userName, long craterId, long quietMs) {
        this.token = token;
        this.userName = userName;
        this.craterId = craterId;
        this.quietMs = quietMs;
    }
}
