package com.silentveil.mixin.jade;

import com.silentveil.SilentVeilConfig;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import snownee.jade.api.Accessor;
import snownee.jade.api.EntityAccessor;
import snownee.jade.api.ITooltip;
import snownee.jade.impl.ObjectDataCenter;
import snownee.jade.overlay.TooltipRenderer;
import snownee.jade.overlay.WailaTickHandler;

@Mixin(value = WailaTickHandler.class, remap = false)
public abstract class JadeWailaTickHandlerMixin {

    @Shadow
    public TooltipRenderer tooltipRenderer;

    @Inject(method = "tickClient", at = @At("TAIL"), remap = false)
    private void silentveil$purgePlayerTooltipOnTick(CallbackInfo ci) {
        if (!SilentVeilConfig.active().jadeBlockPlayers()) {
            return;
        }
        Accessor<?> current = ObjectDataCenter.get();
        if (current instanceof EntityAccessor entityAccessor && entityAccessor.getEntity() instanceof Player) {
            ObjectDataCenter.set(null);
            this.tooltipRenderer = null;
            WailaTickHandler.clearLastNarration();
        }
    }

    @Inject(method = "narrate", at = @At("HEAD"), cancellable = true, remap = false)
    private static void silentveil$cancelPlayerNarration(ITooltip tooltip, boolean dedupe, CallbackInfo ci) {
        if (!SilentVeilConfig.active().jadeBlockPlayers()) {
            return;
        }
        Accessor<?> current = ObjectDataCenter.get();
        if (current instanceof EntityAccessor entityAccessor && entityAccessor.getEntity() instanceof Player) {
            ci.cancel();
        }
    }
}
