package com.silentveil.mixin;

import com.silentveil.SilentVeilConfig;
import com.silentveil.client.ClientEvents;
import com.silentveil.client.OpBypass;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import javax.annotation.Nullable;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {

    @Shadow
    @Final
    public Options options;

    @Inject(method = "handleKeybinds", at = @At("HEAD"))
    private void silentveil$drainBlockedKeybinds(CallbackInfo ci) {
        if (OpBypass.isActive()) {
            return;
        }
        SilentVeilConfig.Values cfg = SilentVeilConfig.active();
        if (cfg.lockChat()) {
            while (this.options.keyChat.consumeClick()) {
            }
            while (this.options.keyCommand.consumeClick()) {
            }
        }
        if (cfg.blockSocialAndReporting()) {
            while (this.options.keySocialInteractions.consumeClick()) {
            }
            this.options.keySocialInteractions.setDown(false);
        }
        if (cfg.blockTabList()) {
            while (this.options.keyPlayerList.consumeClick()) {
            }
            this.options.keyPlayerList.setDown(false);
        }
    }

    @Inject(method = "openChatScreen", at = @At("HEAD"), cancellable = true)
    private void silentveil$cancelOpenChatScreen(String defaultText, CallbackInfo ci) {
        if (SilentVeilConfig.active().lockChat() && !OpBypass.isActive()) {
            ci.cancel();
        }
    }

    @Inject(method = "setScreen", at = @At("HEAD"), cancellable = true)
    private void silentveil$blockRestrictedScreens(@Nullable Screen screen, CallbackInfo ci) {
        if (ClientEvents.isBlockedScreen(screen)) {
            ci.cancel();
        }
    }
}
