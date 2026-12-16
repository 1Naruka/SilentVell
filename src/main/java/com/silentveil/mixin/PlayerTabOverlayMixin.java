package com.silentveil.mixin;

import com.silentveil.SilentVeilConfig;
import com.silentveil.client.OpBypass;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.PlayerTabOverlay;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.Scoreboard;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import javax.annotation.Nullable;

@Mixin(PlayerTabOverlay.class)
public abstract class PlayerTabOverlayMixin {

    @Shadow
    private boolean visible;

    @Inject(method = "setVisible", at = @At("HEAD"), cancellable = true)
    private void silentveil$preventTabListVisible(boolean visible, CallbackInfo ci) {
        if (SilentVeilConfig.active().blockTabList() && !OpBypass.isActive() && visible) {
            this.visible = false;
            ci.cancel();
        }
    }

    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void silentveil$cancelTabListRender(
            GuiGraphics guiGraphics,
            int width,
            Scoreboard scoreboard,
            @Nullable Objective objective,
            CallbackInfo ci
    ) {
        if (SilentVeilConfig.active().blockTabList() && !OpBypass.isActive()) {
            this.visible = false;
            ci.cancel();
        }
    }
}
