package com.silentveil.mixin.jade;

import com.silentveil.SilentVeilConfig;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import snownee.jade.api.EntityAccessor;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.impl.WailaCommonRegistration;

import java.util.Collections;
import java.util.List;

@Mixin(value = WailaCommonRegistration.class, remap = false)
public abstract class JadeWailaCommonRegistrationMixin {

    @Inject(method = "getEntityNBTProviders", at = @At("HEAD"), cancellable = true, remap = false)
    private void silentveil$blockAllServerDataProvidersForPlayers(
            Entity entity,
            CallbackInfoReturnable<List<IServerDataProvider<EntityAccessor>>> cir
    ) {
        if (SilentVeilConfig.active().jadeBlockPlayers() && entity instanceof Player) {
            cir.setReturnValue(Collections.emptyList());
        }
    }
}
