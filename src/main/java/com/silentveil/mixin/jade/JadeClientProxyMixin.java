package com.silentveil.mixin.jade;

import com.silentveil.SilentVeilConfig;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import snownee.jade.api.EntityAccessor;
import snownee.jade.util.ClientProxy;

@Mixin(value = ClientProxy.class, remap = false)
public abstract class JadeClientProxyMixin {

    @Inject(method = "requestEntityData", at = @At("HEAD"), cancellable = true, remap = false)
    private static void silentveil$blockRequestEntityDataForPlayers(EntityAccessor accessor, CallbackInfo ci) {
        if (SilentVeilConfig.active().jadeBlockPlayers() && accessor.getEntity() instanceof Player) {
            ci.cancel();
        }
    }
}
