package com.tbs.mmbots.bots;


import com.tbs.mmbots.album.AlbumHandler;
import com.tbs.mmbots.config.HelloBotProperties;
import com.tbs.mmbots.extensonhandle.AlbumExtension;
import com.tbs.mmbots.extensonhandle.HelloExtension;
import jakarta.annotation.PostConstruct;
import okhttp3.OkHttpClient;
import org.mapdb.DB;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.abilitybots.api.bot.AbilityBot;
import org.telegram.telegrambots.abilitybots.api.util.AbilityExtension;
import org.telegram.telegrambots.client.okhttp.OkHttpTelegramClient;
import org.telegram.telegrambots.meta.api.methods.botapimethods.BotApiMethod;
import org.telegram.telegrambots.meta.api.methods.updates.DeleteWebhook;
import org.telegram.telegrambots.meta.api.methods.updates.SetWebhook;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.webhook.TelegramWebhookBot;

import java.util.List;

@Component
public class HelloBot extends AbilityBot implements TelegramWebhookBot {

    private final HelloBotProperties botProperties;
    private AlbumExtension albumExtension;
    private HelloExtension helloExtension;

    public HelloBot(HelloBotProperties botProperties) {
        super(new OkHttpTelegramClient(new OkHttpClient.Builder().build(), botProperties.getToken()), botProperties.getUserName());
        this.botProperties = botProperties;
    }

    @Autowired
    public void setAlbumExtension(@Qualifier("albumDb") DB db, List<AlbumHandler> handlers) {
        this.albumExtension = new AlbumExtension(db, handlers, botProperties, this);
    }

    @Autowired
    public void setHelloExtension(HelloExtension helloExtension) {
        this.helloExtension = helloExtension;
    }

    @PostConstruct
    public void registerAbilities() {
        onRegister();
    }


    public String getToken() {
        return botProperties.getToken();
    }

    @Override
    public String getBotPath() {
        String webhookUrl = botProperties.getWebhookUrl();
        if (webhookUrl == null || webhookUrl.isBlank()) {
            throw new IllegalStateException("telegram.bot.webhook-url is required in webhook mode");
        }
        return java.net.URI.create(webhookUrl).getRawPath();
    }

    @Override
    public void runSetWebhook() {
        try {
            String webhookUrl = botProperties.getWebhookUrl();
            if (webhookUrl == null || webhookUrl.isBlank()) {
                throw new IllegalStateException("telegram.bot.webhook-url is required in webhook mode");
            }
            getTelegramClient().execute(new SetWebhook(webhookUrl));
        } catch (TelegramApiException e) {
            throw new IllegalStateException("Failed to set Telegram webhook", e);
        }
    }

    @Override
    public void runDeleteWebhook() {
        try {
            getTelegramClient().execute(new DeleteWebhook());
        } catch (TelegramApiException e) {
            throw new IllegalStateException("Failed to delete Telegram webhook", e);
        }
    }

    @Override
    public BotApiMethod<?> consumeUpdate(Update update) {
        consume(update);
        return null;
    }

    @Override
    public long creatorId() {
        return botProperties.getCraterId();
    }


    /**
     * ============================================================
     * 其他实现AbilityExtension的业务类
     * ============================================================
     */


    public AbilityExtension albumExtension() {
        return albumExtension;
    }

    public AbilityExtension helloExtension() {
        return helloExtension;
    }

}
