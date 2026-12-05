package com.tbs.mmbots.bot;


import com.tbs.mmbots.album.AlbumHandler;
import com.tbs.mmbots.extensonhandle.AlbumExtension;
import com.tbs.mmbots.extensonhandle.HelloExtension;
import okhttp3.OkHttpClient;
import org.mapdb.DB;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.abilitybots.api.bot.AbilityBot;
import org.telegram.telegrambots.abilitybots.api.util.AbilityExtension;
import org.telegram.telegrambots.client.okhttp.OkHttpTelegramClient;

import java.util.List;

@Component
public class HelloBot extends AbilityBot {

    private final HelloBotProperties helloBotProperties;


    public HelloBot(HelloBotProperties helloBotProperties) {
        super(new OkHttpTelegramClient(new OkHttpClient.Builder().build(), helloBotProperties.getToken()), helloBotProperties.getUserName());
        this.helloBotProperties = helloBotProperties;
    }


    public String getToken() {
        return helloBotProperties.getToken();
    }

    @Override
    public long creatorId() {
        return helloBotProperties.getCraterId();   // 换成你自己的 Telegram 用户 ID
    }


    /**
     * ============================================================
     * 其他实现AbilityExtension的业务类
     * ============================================================
     */


    private AlbumExtension albumExtension;

    @Autowired
    public void setAlbumExtension(@Qualifier("albumDb") DB db, List<AlbumHandler> handlers,
                                  HelloBotProperties props) {
        this.albumExtension = new AlbumExtension(db, handlers, props, this);
    }


    public AbilityExtension albumExtension() {
        return albumExtension;
    }


    private HelloExtension helloExtension;

    @Autowired
    public void setHelloExtension(HelloExtension helloExtension) {
        this.helloExtension = helloExtension;
    }


    public AbilityExtension helloExtension() {
        return helloExtension;
    }

}