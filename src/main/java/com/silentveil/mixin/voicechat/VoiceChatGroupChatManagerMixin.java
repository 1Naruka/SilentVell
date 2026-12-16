package com.silentveil.mixin.voicechat;

import com.silentveil.SilentVeilConfig;
import com.silentveil.client.OpBypass;
import com.silentveil.compat.voicechat.VoiceChatCompat;
import de.maxhenkel.voicechat.voice.client.GroupChatManager;
import de.maxhenkel.voicechat.voice.common.PlayerState;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(value = GroupChatManager.class, remap = false)
public abstract class VoiceChatGroupChatManagerMixin {

    @Inject(method = "getGroupMembers(Z)Ljava/util/List;", at = @At("RETURN"), remap = false)
    private static void silentveil$sortGroupHudMembersAnonymously(
            boolean includeSelf,
            CallbackInfoReturnable<List<PlayerState>> cir
    ) {
        if (SilentVeilConfig.active().svcHideGroupHud() && !OpBypass.isActive()) {
            List<PlayerState> members = cir.getReturnValue();
            if (members != null) {
                members.sort((a, b) -> VoiceChatCompat.compareGroupMembers(a.getUuid(), b.getUuid()));
            }
        }
    }

    @Inject(method = "renderIcons", at = @At("HEAD"), cancellable = true, remap = false)
    private static void silentveil$cancelGroupHudIconsRender(GuiGraphics guiGraphics, CallbackInfo ci) {
        if (SilentVeilConfig.active().svcHideGroupHud() && !OpBypass.isActive()) {
            ci.cancel();
        }
    }
}
