package com.silentveil.mixin.voicechat;

import com.silentveil.SilentVeilConfig;
import com.silentveil.client.OpBypass;
import de.maxhenkel.voicechat.VoicechatClient;
import de.maxhenkel.voicechat.gui.volume.PlayerVolumeEntry;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.UUID;

// Save by UUID directly so SVC does not write real usernames into player-volumes.properties.
@Mixin(value = PlayerVolumeEntry.AdjustPlayerVolumeEntry.class, remap = false)
public abstract class VoiceChatAdjustPlayerVolumeEntryMixin {

    @Shadow
    @Final
    private UUID playerUUID;

    @Inject(method = "save", at = @At("HEAD"), cancellable = true, remap = false)
    private void silentveil$saveWithoutUsernameComment(double value, CallbackInfo ci) {
        if (SilentVeilConfig.active().svcAnonymousVolumes() && !OpBypass.isActive()) {
            VoicechatClient.PLAYER_VOLUME_CONFIG.setVolume(this.playerUUID, value);
            VoicechatClient.PLAYER_VOLUME_CONFIG.save();
            ci.cancel();
        }
    }
}
