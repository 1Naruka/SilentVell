package com.silentveil.mixin;

import com.silentveil.SilentVeilConfig;
import com.silentveil.client.OpBypass;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.InBedChatScreen;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(InBedChatScreen.class)
public abstract class InBedChatScreenMixin {

    @Inject(method = "charTyped", at = @At("HEAD"), cancellable = true)
    private void silentveil$blockBedChatTyping(char codePoint, int modifiers, CallbackInfoReturnable<Boolean> cir) {
        if (SilentVeilConfig.active().lockChat() && !OpBypass.isActive()) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
    private void silentveil$blockBedChatEnterButAllowEscape(
            int keyCode,
            int scanCode,
            int modifiers,
            CallbackInfoReturnable<Boolean> cir
    ) {
        if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
            return;
        }
        if (SilentVeilConfig.active().lockChat() && !OpBypass.isActive() && (keyCode == GLFW.GLFW_KEY_ENTER || keyCode == GLFW.GLFW_KEY_KP_ENTER)) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "onPlayerWokeUp", at = @At("HEAD"), cancellable = true)
    private void silentveil$ensureCleanWakeUp(CallbackInfo ci) {
        if (SilentVeilConfig.active().lockChat() && !OpBypass.isActive()) {
            Minecraft.getInstance().setScreen(null);
            ci.cancel();
        }
    }
}
