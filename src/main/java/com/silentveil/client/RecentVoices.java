package com.silentveil.client;

import com.silentveil.SilentVeilConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public final class RecentVoices {
    private static final ConcurrentHashMap<UUID, Long> LAST_SPOKEN_MS = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<UUID, Integer> VOICE_NUMBERS = new ConcurrentHashMap<>();
    private static final AtomicInteger NEXT_NUMBER = new AtomicInteger(1);

    private RecentVoices() {
    }

    private static long recentWindowMs() {
        return SilentVeilConfig.active().svcRecentVoiceSeconds() * 1000L;
    }

    public static void record(UUID playerUuid) {
        if (playerUuid == null || isLocalPlayer(playerUuid)) {
            return;
        }
        LAST_SPOKEN_MS.put(playerUuid, System.currentTimeMillis());
        VOICE_NUMBERS.computeIfAbsent(playerUuid, ignored -> NEXT_NUMBER.getAndIncrement());
    }

    public static int numberOf(UUID playerUuid) {
        if (playerUuid == null) {
            return 0;
        }
        return VOICE_NUMBERS.computeIfAbsent(playerUuid, ignored -> NEXT_NUMBER.getAndIncrement());
    }

    public static MutableComponent labelOf(UUID playerUuid) {
        return Component.translatable("silentveil.voice.label", numberOf(playerUuid));
    }

    public static long lastSpokenAt(UUID playerUuid) {
        return playerUuid == null ? 0L : LAST_SPOKEN_MS.getOrDefault(playerUuid, 0L);
    }

    public static Set<UUID> recentSpeakers() {
        long now = System.currentTimeMillis();
        long windowMs = recentWindowMs();
        Set<UUID> result = new HashSet<>();
        if (windowMs <= 0L) {
            return result;
        }
        for (Map.Entry<UUID, Long> entry : LAST_SPOKEN_MS.entrySet()) {
            UUID uuid = entry.getKey();
            long ts = entry.getValue();
            if (now - ts <= windowMs) {
                if (!isLocalPlayer(uuid)) {
                    result.add(uuid);
                }
            } else {
                LAST_SPOKEN_MS.remove(uuid, ts);
            }
        }
        return result;
    }

    public static void clear() {
        LAST_SPOKEN_MS.clear();
        VOICE_NUMBERS.clear();
        NEXT_NUMBER.set(1);
    }

    private static boolean isLocalPlayer(UUID uuid) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player != null && uuid.equals(player.getUUID())) {
            return true;
        }
        return uuid.equals(mc.getUser().getGameProfile().getId());
    }
}
