package com.tbs.mmbots.config;

import com.tbs.mmbots.bot.HelloBot;
import com.tbs.mmbots.bot.HelloBotProperties;
import jakarta.annotation.PreDestroy;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.telegram.telegrambots.longpolling.TelegramBotsLongPollingApplication;

@Configuration
@EnableConfigurationProperties(HelloBotProperties.class)
public class BotRegistrationConfig implements CommandLineRunner {

    /// 管理bot
    private final TelegramBotsLongPollingApplication botsApp =
            new TelegramBotsLongPollingApplication();
    private final HelloBot helloBot;


    public BotRegistrationConfig(HelloBot helloBot) {
        this.helloBot = helloBot;
    }

    @PreDestroy
    public void shutdown() throws Exception {
        botsApp.close();
    }

    @Override
    public void run(String... args) throws Exception {
        // 扫描方法注册
        helloBot.onRegister();
        // ← 关键：先初始化 abilities/replies
        botsApp.registerBot(helloBot.getToken(), helloBot);
    }
}