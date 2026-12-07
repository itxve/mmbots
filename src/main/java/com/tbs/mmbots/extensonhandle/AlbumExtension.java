package com.tbs.mmbots.extensonhandle;

import com.tbs.mmbots.album.AlbumCollector;
import com.tbs.mmbots.album.AlbumHandler;
import com.tbs.mmbots.bots.HelloBot;
import com.tbs.mmbots.config.HelloBotProperties;
import org.mapdb.DB;
import org.telegram.telegrambots.abilitybots.api.objects.Ability;
import org.telegram.telegrambots.abilitybots.api.objects.Locality;
import org.telegram.telegrambots.abilitybots.api.objects.Privacy;
import org.telegram.telegrambots.abilitybots.api.util.AbilityExtension;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.message.Message;

import java.util.List;

public class AlbumExtension implements AbilityExtension {

    private final AlbumCollector albumCollector;


    public AlbumExtension(DB db, List<AlbumHandler> handlers,
                          HelloBotProperties props, HelloBot helloBot) {
        this.albumCollector = new AlbumCollector(db, handlers, props, helloBot);
    }

    /**
     * ============================================================
     * 媒体组（Album）收集入口 —— DEFAULT Ability
     * ============================================================
     * 【它是什么】
     * 这是本 Bot 的「兜底消息入口」。Telegram 用户发「非命令」消息（发图、
     * 发视频、发文件、发一段文字……没有 /xxx 前缀）时，不会命中任何命令型
     * Ability，最终都会流到这里。我们只关心其中的「媒体消息」，把它转交给
     * AlbumCollector 去做「按 mediaGroupId 聚合 + 超时判定 + 分发给 Handler」。
     * <p>
     * 【为什么用 DEFAULT + 不用 Flag】
     * - AbilityBot 的 Flag 是 AND 语义（allMatch），一条消息不可能同时是
     * PHOTO、VIDEO、DOCUMENT，写在一起永远为 false，根本收不到东西。
     * - 想要「图 或 视频 或 文件」的 OR 语义，只能在 action 里用
     * hasPhoto() || hasVideo() || hasDocument() 自己判断。
     * - 因此这里【故意不声明 .flag(...)】，改在 action 内做类型过滤。
     * <p>
     * 【约束 / 注意事项】
     * - 一个 Bot 只能有一个 DEFAULT Ability，勿重复定义。
     * - 有命令（/xxx）的消息不会进这里，只有非命令消息才进。
     * - .input(0)：DEFAULT 不按参数解析，写 0 仅为了语义清晰（明确不收参数）。
     * - action 运行在长轮询线程，务必「轻量转发」，不要在此做下载/转码等重活。
     * <p>
     * 【数据流】
     * 用户发媒体（非命令）
     * → 不匹配任何 /命令
     * → 流入本 DEFAULT Ability
     * → action 内做类型校验（图/视频/文件）
     * → albumCollector.onMedia(update)   // 聚合 + 超时 + 分发
     * → 各 AlbumHandler.onAlbumReady(...) // 业务落地
     * ============================================================
     */
    public Ability collectAlbum() {
        return Ability.builder()
                // ---- ① 身份：兜底入口（非命令消息才进）----
                .name("default")

                // ---- ② 权限 / 范围：所有人、任何聊天位置都能触发 ----
                .privacy(Privacy.PUBLIC)
                .locality(Locality.ALL)

                // ---- ③ 参数：DEFAULT 不解析参数，写 0 表意「不收参数」----
                .input(0)

                // ---- ④ 注意：这里【不写 .flag(...)】----
                // Flag 是 AND 语义，无法表达「图或视频或文件」。
                // 类型过滤下放到 action 里用 || 判断（见下方）。

                // ---- ⑤ 行为：轻量转发给 Collector，不做重活 ----
                .action(ctx -> {
                    Update update = ctx.update();
                    Message msg = update.getMessage();

                    // 防御：极端情况下 message 可能为 null
                    if (msg == null) {
                        return;
                    }

//                    // OR 语义的类型过滤：只处理媒体，其它（纯文本/贴纸等）忽略
//                    boolean isMedia = msg.hasPhoto()
//                            || msg.hasVideo()
//                            || msg.hasDocument();
//                    if (!isMedia) {
//                        return;
//                    }

                    // 转发给 Collector：内部负责 mediaGroupId 聚合、
                    // 静默超时判定、DB 持久化、以及最终分发给各 AlbumHandler。
                    albumCollector.onMedia(update, ctx);
                })
                .build();
    }
}
