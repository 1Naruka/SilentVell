package com.silentveil.compat.voicechat;

import com.mojang.logging.LogUtils;
import com.silentveil.client.RecentVoices;
import de.maxhenkel.voicechat.gui.group.GroupList;
import de.maxhenkel.voicechat.gui.group.JoinGroupList;
import de.maxhenkel.voicechat.gui.volume.AdjustVolumeList;
import de.maxhenkel.voicechat.voice.client.ClientManager;
import de.maxhenkel.voicechat.voice.client.ClientPlayerStateManager;
import de.maxhenkel.voicechat.voice.client.ClientVoicechat;
import de.maxhenkel.voicechat.voice.client.TalkCache;
import de.maxhenkel.voicechat.voice.common.PlayerState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import org.slf4j.Logger;

import javax.annotation.Nullable;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class VoiceChatCompat {
    private static final Logger LOGGER = LogUtils.getLogger();

    // Optional SVC 2.7+ methods that do not exist in 2.6.x.
    @Nullable
    private static final Method IS_SHOWING_PLAYERS_METHOD = findOptionalMethod(AdjustVolumeList.class, "isShowingPlayers");
    @Nullable
    private static final Method IS_DISABLED_OR_FORCE_DISABLED_METHOD = findOptionalMethod(PlayerState.class, "isDisabledOrForceDisabled");
    private static boolean loggedReflectionFailure;

    private VoiceChatCompat() {
    }

    @Nullable
    private static Method findOptionalMethod(Class<?> owner, String name) {
        try {
            return owner.getMethod(name);
        } catch (NoSuchMethodException e) {
            return null;
        }
    }

    public static boolean isOwnUuid(@Nullable UUID uuid) {
        if (uuid == null) {
            return false;
        }
        ClientPlayerStateManager manager = ClientManager.getPlayerStateManager();
        if (manager != null && uuid.equals(manager.getOwnID())) {
            return true;
        }
        LocalPlayer player = Minecraft.getInstance().player;
        return player != null && uuid.equals(player.getUUID());
    }

    public static boolean isTalking(@Nullable UUID uuid) {
        if (uuid == null) {
            return false;
        }
        ClientVoicechat client = ClientManager.getClient();
        if (client == null) {
            return false;
        }
        TalkCache talkCache = client.getTalkCache();
        return talkCache != null && talkCache.isTalking(uuid);
    }

    public static boolean isStateDisabled(PlayerState state) {
        if (IS_DISABLED_OR_FORCE_DISABLED_METHOD != null) {
            try {
                if (IS_DISABLED_OR_FORCE_DISABLED_METHOD.invoke(state) instanceof Boolean disabled) {
                    return disabled;
                }
            } catch (ReflectiveOperationException e) {
                logReflectionFailureOnce("PlayerState#isDisabledOrForceDisabled", e);
            }
        }
        return state.isDisabled();
    }

    public static boolean isShowingPlayersTab(AdjustVolumeList list) {
        if (IS_SHOWING_PLAYERS_METHOD == null) {
            return true;
        }
        try {
            if (IS_SHOWING_PLAYERS_METHOD.invoke(list) instanceof Boolean showing) {
                return showing;
            }
        } catch (ReflectiveOperationException e) {
            logReflectionFailureOnce("AdjustVolumeList#isShowingPlayers", e);
        }
        return true;
    }

    public static List<PlayerState> collectEligiblePlayerStates(
            @Nullable UUID aimedUuid,
            @Nullable Map<UUID, PlayerState> existingStates
    ) {
        ClientPlayerStateManager stateManager = ClientManager.getPlayerStateManager();
        Set<UUID> eligibleUuids = new LinkedHashSet<>();

        if (aimedUuid != null && !isOwnUuid(aimedUuid)) {
            eligibleUuids.add(aimedUuid);
        }

        eligibleUuids.addAll(RecentVoices.recentSpeakers());

        if (stateManager != null) {
            for (PlayerState state : stateManager.getPlayerStates(false)) {
                UUID uuid = state.getUuid();
                if (!isOwnUuid(uuid) && isTalking(uuid)) {
                    RecentVoices.record(uuid);
                    eligibleUuids.add(uuid);
                }
            }
        }

        List<PlayerState> resolved = new ArrayList<>(eligibleUuids.size());
        for (UUID uuid : eligibleUuids) {
            if (isOwnUuid(uuid)) {
                continue;
            }
            PlayerState state = stateManager != null ? stateManager.getState(uuid) : null;
            if (state == null && existingStates != null) {
                state = existingStates.get(uuid);
            }
            if (state != null) {
                resolved.add(state);
            }
        }

        resolved.sort((a, b) -> compareAnonymousPlayers(a.getUuid(), b.getUuid(), aimedUuid));
        return resolved;
    }

    public static List<UUID> collectEligibleOrderedUuids(@Nullable UUID aimedUuid) {
        List<PlayerState> states = collectEligiblePlayerStates(aimedUuid, null);
        List<UUID> uuids = new ArrayList<>(states.size());
        for (PlayerState state : states) {
            uuids.add(state.getUuid());
        }
        return uuids;
    }

    private static int compareAnonymousPlayers(UUID a, UUID b, @Nullable UUID aimedUuid) {
        boolean aTalking = isTalking(a);
        boolean bTalking = isTalking(b);
        if (aTalking != bTalking) {
            return aTalking ? -1 : 1;
        }

        boolean aAimed = a.equals(aimedUuid);
        boolean bAimed = b.equals(aimedUuid);
        if (aAimed != bAimed) {
            return aAimed ? -1 : 1;
        }

        long aLast = RecentVoices.lastSpokenAt(a);
        long bLast = RecentVoices.lastSpokenAt(b);
        if (aLast != bLast) {
            return Long.compare(bLast, aLast);
        }

        return Integer.compare(RecentVoices.numberOf(a), RecentVoices.numberOf(b));
    }

    public static int compareGroupMembers(UUID a, UUID b) {
        boolean aSelf = isOwnUuid(a);
        boolean bSelf = isOwnUuid(b);
        if (aSelf != bSelf) {
            return aSelf ? -1 : 1;
        }
        return Integer.compare(RecentVoices.numberOf(a), RecentVoices.numberOf(b));
    }

    public static void refreshOpenScreens() {
        AdjustVolumeList.update();
        GroupList.update();
        JoinGroupList.update();
    }

    private static void logReflectionFailureOnce(String target, ReflectiveOperationException e) {
        if (!loggedReflectionFailure) {
            loggedReflectionFailure = true;
            LOGGER.warn("Failed to invoke optional Simple Voice Chat method {}, falling back to 2.6 behavior", target, e);
        }
    }
}
