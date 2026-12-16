package com.silentveil.mixin.voicechat;

import com.silentveil.SilentVeilConfig;
import com.silentveil.client.OpBypass;
import de.maxhenkel.voicechat.debug.DebugOverlay;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = DebugOverlay.class, remap = false)
public abstract class VoiceChatDebugOverlayMixin {

    @Inject(method = "toggle", at = @At("HEAD"), cancellable = true, remap = false)
    private void silentveil$blockDebugOverlayToggle(CallbackInfo ci) {
        if (SilentVeilConfig.active().svcBlockDebugOverlay() && !OpBypass.isActive()) {
            ci.cancel();
        }
    }

    @Inject(method = "render", at = @At("HEAD"), cancellable = true, remap = false)
    private void silentveil$blockDebugOverlayRender(GuiGraphics gui, float tickDelta, CallbackInfo ci) {
        if (SilentVeilConfig.active().svcBlockDebugOverlay() && !OpBypass.isActive()) {
            ci.cancel();
        }
    }
}
