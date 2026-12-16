package com.silentveil.client;

import com.silentveil.SilentVeilConfig;
import net.minecraft.client.player.LocalPlayer;

import javax.annotation.Nullable;

public final class OpBypass {
    private static boolean enabled;
    private static int lastPermissionLevel = -1;

    private OpBypass() {
    }

    public static boolean isActive() {
        return enabled && SilentVeilConfig.active().allowOpBypass();
    }

    public static void reset() {
        enabled = false;
        lastPermissionLevel = -1;
    }

    public static boolean canToggle(@Nullable LocalPlayer player) {
        SilentVeilConfig.Values cfg = SilentVeilConfig.active();
        if (!cfg.allowOpBypass() || player == null) {
            return false;
        }
        int minLevel = cfg.opPermissionLevel();
        return player.hasPermissions(minLevel)
                || (lastPermissionLevel >= minLevel && player.getPermissionLevel() == 0);
    }

    public static boolean toggle(@Nullable LocalPlayer player) {
        if (!canToggle(player)) {
            enabled = false;
            return false;
        }
        if (lastPermissionLevel < 0) {
            lastPermissionLevel = player.getPermissionLevel();
        }
        enabled = !enabled;
        return enabled;
    }

    public static void onPermissionLevelChanged(int level) {
        lastPermissionLevel = level;
        if (enabled && level < SilentVeilConfig.active().opPermissionLevel()) {
            enabled = false;
            ClientEvents.onBypassRevoked();
        }
    }

    public static void onConfigChanged() {
        SilentVeilConfig.Values cfg = SilentVeilConfig.active();
        if (!cfg.allowOpBypass()) {
            if (enabled) {
                enabled = false;
                ClientEvents.onBypassRevoked();
            }
            return;
        }
        if (enabled && lastPermissionLevel >= 0 && lastPermissionLevel < cfg.opPermissionLevel()) {
            enabled = false;
            ClientEvents.onBypassRevoked();
        }
    }
}
