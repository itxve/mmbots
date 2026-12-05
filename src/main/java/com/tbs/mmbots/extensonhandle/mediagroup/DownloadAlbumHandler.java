package com.tbs.mmbots.extensonhandle.mediagroup;

import com.tbs.mmbots.album.AlbumHandler;
import com.tbs.mmbots.entity.Album;
import com.tbs.mmbots.service.AlbumMediaService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.abilitybots.api.bot.AbilityBot;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.message.Message;

import java.time.LocalDateTime;
import java.util.List;

@Component
@AllArgsConstructor
public class DownloadAlbumHandler implements AlbumHandler {

    private final AlbumMediaService albumMediaService;

    @Override
    public boolean shouldHandle(long chatId, String mediaGroupId, List<Message> soFar) {
        return true; // 或按群过滤
    }

    @Override
    public void onAlbumReady(AbilityBot bot, String key, long chatId, String mediaGroupId, List<Message> msgs) {

        msgs.forEach(msg -> {
            Album entity = new Album();
            entity.setChatId(chatId);
            entity.setCaption(msg.getCaption());
            entity.setMsgId(msg.getMessageId().longValue());
            entity.setUserId(msg.getFrom().getId());
            entity.setUserName(msg.getFrom().getUserName());
            entity.setMediaGroupId(mediaGroupId);
            entity.setCreateTime(LocalDateTime.now());
            albumMediaService.save(entity);
        });

        // 下载/转发/落库
        bot.getSilent().execute(SendMessage.builder().chatId(chatId).text("mediaGroupId :" + mediaGroupId).build());
        System.out.printf("key:{0}, chatId:{0}, mediaGroupId:{0}%n", key, chatId, mediaGroupId);

    }
}