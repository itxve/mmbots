package com.tbs.mmbots.album;

import com.tbs.mmbots.config.HelloBotProperties;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.mapdb.DB;
import org.mapdb.Serializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.telegram.telegrambots.abilitybots.api.bot.AbilityBot;
import org.telegram.telegrambots.abilitybots.api.objects.MessageContext;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.message.Message;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class AlbumCollector {

    private static final Logger log = LoggerFactory.getLogger(AlbumCollector.class);
    private static final String ALBUM_MAP = "pendingAlbums";
    private static long QUIET_MS;
    private final DB db;
    private final List<AlbumHandler> handlers;
    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
    private final Map<String, List<Message>> mem = new ConcurrentHashMap<>();
    private final Map<String, Long> lastSeen = new ConcurrentHashMap<>();
    private final Map<String, List<byte[]>> store;
    private final AbilityBot bot;


    public AlbumCollector(DB db, List<AlbumHandler> handlers,
                          HelloBotProperties props, AbilityBot bot) {
        this(db, handlers, bot);
        // 最近500ms 限制
        QUIET_MS = Long.max(500, props.getQuietMs());
    }

    @SuppressWarnings("unchecked")
    public AlbumCollector(DB db, List<AlbumHandler> handlers, AbilityBot bot) {
        this.db = db;
        this.handlers = handlers == null ? new ArrayList<>() : new ArrayList<>(handlers);
        this.store = db.hashMap(ALBUM_MAP)
                .keySerializer(Serializer.STRING)
                .valueSerializer(Serializer.JAVA)
                .createOrOpen();
        this.bot = bot;
    }

    private static String key(long chatId, String mediaGroupId) {
        return chatId + ":" + mediaGroupId;
    }

    private static byte[] serialize(Message m) {
        try (ByteArrayOutputStream bos = new ByteArrayOutputStream();
             ObjectOutputStream oos = new ObjectOutputStream(bos)) {
            oos.writeObject(m);
            return bos.toByteArray();
        } catch (Exception e) {
            log.warn("序列化 Message 失败", e);
            return null;
        }
    }

    private static Message deserialize(byte[] b) {
        if (b == null) return null;
        try (ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(b))) {
            return (Message) ois.readObject();
        } catch (Exception e) {
            log.warn("反序列化 Message 失败", e);
            return null;
        }
    }

    /**
     * 恢复 DB 里未收齐的组（重启不丢）
     */
    @PostConstruct
    public void start() {
        if (store.isEmpty()) return;
        log.info("恢复 {} 个未收齐的媒体组", store.size());
        for (Map.Entry<String, List<byte[]>> e : store.entrySet()) {
            String k = e.getKey();
            List<Message> msgs = new ArrayList<>();
            for (byte[] b : e.getValue()) {
                Message m = deserialize(b);
                if (m != null) msgs.add(m);
            }
            if (!msgs.isEmpty()) {
                mem.put(k, msgs);
                lastSeen.put(k, System.currentTimeMillis());
                scheduler.schedule(() -> flushIfQuiet(k), QUIET_MS, TimeUnit.MILLISECONDS);
            } else {
                store.remove(k);
            }
        }
        db.commit();
    }

    /**
     * 关闭兜底：把没收齐的也分发掉，清 DB，关线程池
     */
    @PreDestroy
    public void shutdown() {
        for (Map.Entry<String, List<Message>> e : mem.entrySet()) {
            dispatch(e.getKey(), e.getValue());
            store.remove(e.getKey());
        }
        mem.clear();
        lastSeen.clear();
        db.commit();
        scheduler.shutdownNow();
    }

    // ---------- 收到媒体（由 bot 的 DEFAULT ability 调用）----------
    public void onMedia(Update update, MessageContext ctx) {
        Message msg = update.getMessage();
        if (msg == null) return;
        String mgId = msg.getMediaGroupId();
        if (mgId == null || mgId.isBlank()) {
            return;
        }

        String k = key(msg.getChatId(), mgId);
        List<Message> soFar = mem.computeIfAbsent(k, x -> new ArrayList<>());
        soFar.add(msg);

        // 首条到达时做一次过滤：任一 handler 拒绝则整组丢弃
        if (soFar.size() == 1 && !passesFilter(msg.getChatId(), mgId, soFar)) {
            mem.remove(k);
            lastSeen.remove(k);
            store.remove(k);
            db.commit();
            return;
        }

        lastSeen.put(k, System.currentTimeMillis());
        persist(k, msg);
        scheduler.schedule(() -> flushIfQuiet(k), QUIET_MS, TimeUnit.MILLISECONDS);
    }

    private boolean passesFilter(long chatId, String mgid, List<Message> soFar) {
        for (AlbumHandler h : handlers) {
            try {
                if (!h.shouldHandle(chatId, mgid, soFar)) return false;
            } catch (Exception e) {
                log.warn("shouldHandle 失败: {}", h.getClass().getSimpleName(), e);
            }
        }
        return true;
    }

    private void flushIfQuiet(String k) {
        Long seen = lastSeen.get(k);
        if (seen == null) return;
        if (System.currentTimeMillis() - seen < QUIET_MS - 50) {
            scheduler.schedule(() -> flushIfQuiet(k), QUIET_MS, TimeUnit.MILLISECONDS);
            return;
        }
        List<Message> group = mem.remove(k);
        lastSeen.remove(k);
        store.remove(k);
        db.commit();
        if (group != null && !group.isEmpty()) {
            dispatch(k, group);
        }
    }

    private void dispatch(String k, List<Message> group) {
        long chatId = group.get(0).getChatId();
        String mgid = k.contains(":") ? k.substring(k.indexOf(':') + 1) : k;
        for (AlbumHandler h : handlers) {
            try {
                h.onAlbumReady(bot, k, chatId, mgid, group);
            } catch (Exception e) {
                log.warn("onAlbumReady 失败: {}", h.getClass().getSimpleName(), e);
            }
        }
    }

    private synchronized void persist(String k, Message msg) {
        byte[] bytes = serialize(msg);
        if (bytes == null) return;
        List<byte[]> list = store.computeIfAbsent(k, x -> new ArrayList<>());
        list.add(bytes);
        db.commit();
    }
}
