package com.silentveil.mixin.jade;

import com.silentveil.SilentVeilConfig;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import snownee.jade.api.Accessor;
import snownee.jade.api.EntityAccessor;
import snownee.jade.impl.ObjectDataCenter;
import snownee.jade.overlay.OverlayRenderer;
import snownee.jade.overlay.TooltipRenderer;
import snownee.jade.overlay.WailaTickHandler;

@Mixin(value = OverlayRenderer.class, remap = false)
public abstract class JadeOverlayRendererMixin {

    @Shadow
    private static TooltipRenderer lingerTooltip;

    @Unique
    private static boolean silentveil$isPlayerTargetActive() {
        if (!SilentVeilConfig.active().jadeBlockPlayers()) {
            return false;
        }
        Accessor<?> current = ObjectDataCenter.get();
        return current instanceof EntityAccessor entityAccessor && entityAccessor.getEntity() instanceof Player;
    }

    @Unique
    private static void silentveil$clearOverlayState() {
        WailaTickHandler.instance().tooltipRenderer = null;
        lingerTooltip = null;
        ObjectDataCenter.set(null);
        WailaTickHandler.clearLastNarration();
    }

    @Inject(method = "shouldShow", at = @At("HEAD"), cancellable = true, remap = false)
    private static void silentveil$neverShowForPlayer(CallbackInfoReturnable<Boolean> cir) {
        if (silentveil$isPlayerTargetActive()) {
            silentveil$clearOverlayState();
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "renderOverlay478757", at = @At("HEAD"), cancellable = true, remap = false)
    private static void silentveil$cancelOverlayTickForPlayer(GuiGraphics guiGraphics, CallbackInfo ci) {
        if (silentveil$isPlayerTargetActive()) {
            silentveil$clearOverlayState();
            ci.cancel();
        }
    }

    @Inject(method = "renderOverlay", at = @At("HEAD"), cancellable = true, remap = false)
    private static void silentveil$cancelOverlayDrawForPlayer(TooltipRenderer tooltip, GuiGraphics guiGraphics, CallbackInfo ci) {
        if (silentveil$isPlayerTargetActive()) {
            silentveil$clearOverlayState();
            ci.cancel();
        }
    }
}
