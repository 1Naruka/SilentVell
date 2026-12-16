package com.silentveil.mixin.voicechat;

import com.silentveil.SilentVeilConfig;
import com.silentveil.client.RecentVoices;
import de.maxhenkel.voicechat.voice.client.ClientManager;
import de.maxhenkel.voicechat.voice.client.ClientPlayerStateManager;
import de.maxhenkel.voicechat.voice.client.TalkCache;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.UUID;

@Mixin(value = TalkCache.class, remap = false)
public abstract class VoiceChatTalkCacheMixin {

    @Inject(method = "updateLevel", at = @At("HEAD"), remap = false)
    private void silentveil$recordRecentSpeaker(
            UUID id,
            String category,
            boolean whispering,
            short[] audio,
            CallbackInfo ci
    ) {
        SilentVeilConfig.Values cfg = SilentVeilConfig.active();
        if (id == null || (!cfg.svcAnonymousVolumes() && !cfg.svcHideGroupHud())) {
            return;
        }
        ClientPlayerStateManager stateManager = ClientManager.getPlayerStateManager();
        if (stateManager != null) {
            if (id.equals(stateManager.getOwnID())) {
                return;
            }
            if (stateManager.getState(id) == null) {
                Minecraft mc = Minecraft.getInstance();
                if (mc.level == null || mc.level.getPlayerByUUID(id) == null) {
                    return;
                }
            }
        }
        RecentVoices.record(id);
    }
}
