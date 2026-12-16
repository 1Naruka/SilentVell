package com.silentveil.mixin.jade;

import com.silentveil.SilentVeilConfig;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import snownee.jade.api.EntityAccessor;
import snownee.jade.api.IJadeProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.ui.IElement;
import snownee.jade.impl.EntityAccessorClientHandler;

import java.util.function.Function;

@Mixin(value = EntityAccessorClientHandler.class, remap = false)
public abstract class JadeEntityAccessorClientHandlerMixin {

    @Inject(method = "shouldDisplay(Lsnownee/jade/api/EntityAccessor;)Z", at = @At("HEAD"), cancellable = true, remap = false)
    private void silentveil$neverDisplayPlayer(EntityAccessor accessor, CallbackInfoReturnable<Boolean> cir) {
        if (SilentVeilConfig.active().jadeBlockPlayers() && accessor.getEntity() instanceof Player) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "shouldRequestData(Lsnownee/jade/api/EntityAccessor;)Z", at = @At("HEAD"), cancellable = true, remap = false)
    private void silentveil$neverRequestPlayerDataFlag(EntityAccessor accessor, CallbackInfoReturnable<Boolean> cir) {
        if (SilentVeilConfig.active().jadeBlockPlayers() && accessor.getEntity() instanceof Player) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "requestData(Lsnownee/jade/api/EntityAccessor;)V", at = @At("HEAD"), cancellable = true, remap = false)
    private void silentveil$cancelRequestPlayerData(EntityAccessor accessor, CallbackInfo ci) {
        if (SilentVeilConfig.active().jadeBlockPlayers() && accessor.getEntity() instanceof Player) {
            ci.cancel();
        }
    }

    @Inject(method = "getIcon(Lsnownee/jade/api/EntityAccessor;)Lsnownee/jade/api/ui/IElement;", at = @At("HEAD"), cancellable = true, remap = false)
    private void silentveil$nullPlayerIcon(EntityAccessor accessor, CallbackInfoReturnable<IElement> cir) {
        if (SilentVeilConfig.active().jadeBlockPlayers() && accessor.getEntity() instanceof Player) {
            cir.setReturnValue(null);
        }
    }

    @Inject(method = "gatherComponents(Lsnownee/jade/api/EntityAccessor;Ljava/util/function/Function;)V", at = @At("HEAD"), cancellable = true, remap = false)
    private void silentveil$cancelGatherPlayerComponents(
            EntityAccessor accessor,
            Function<IJadeProvider, ITooltip> tooltipProvider,
            CallbackInfo ci
    ) {
        if (SilentVeilConfig.active().jadeBlockPlayers() && accessor.getEntity() instanceof Player) {
            ci.cancel();
        }
    }
}
