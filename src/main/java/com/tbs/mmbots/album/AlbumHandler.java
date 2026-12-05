package com.tbs.mmbots.album;

import org.telegram.telegrambots.abilitybots.api.bot.AbilityBot;
import org.telegram.telegrambots.meta.api.objects.message.Message;

import java.util.List;

public interface AlbumHandler {

    /**
     * 媒体组收齐时回调（消息按到达顺序）。必须实现。
     */
    void onAlbumReady(AbilityBot bot, String key, long chatId, String mediaGroupId, List<Message> messages);

    /**
     * 是否处理该媒体组。组首条到达时判定一次；返回 false 整组丢弃。
     * 默认全处理。可按 chatId / 用户 / 类型过滤。
     */
    default boolean shouldHandle(long chatId, String mediaGroupId, List<Message> soFar) {
        return true;
    }
}