package com.silentveil.mixin.jade;

import com.silentveil.SilentVeilConfig;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import snownee.jade.api.IEntityComponentProvider;
import snownee.jade.impl.WailaClientRegistration;

import java.util.Collections;
import java.util.List;
import java.util.function.Predicate;

@Mixin(value = WailaClientRegistration.class, remap = false)
public abstract class JadeWailaClientRegistrationMixin {

    @Inject(method = "shouldHide(Lnet/minecraft/world/entity/Entity;)Z", at = @At("HEAD"), cancellable = true, remap = false)
    private void silentveil$alwaysHidePlayers(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        if (SilentVeilConfig.active().jadeBlockPlayers() && entity instanceof Player) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "getEntityProviders", at = @At("HEAD"), cancellable = true, remap = false)
    private void silentveil$blockAllEntityProvidersForPlayers(
            Entity entity,
            Predicate<IEntityComponentProvider> filter,
            CallbackInfoReturnable<List<IEntityComponentProvider>> cir
    ) {
        if (SilentVeilConfig.active().jadeBlockPlayers() && entity instanceof Player) {
            cir.setReturnValue(Collections.emptyList());
        }
    }

    @Inject(method = "getEntityIconProviders", at = @At("HEAD"), cancellable = true, remap = false)
    private void silentveil$blockAllEntityIconProvidersForPlayers(
            Entity entity,
            Predicate<IEntityComponentProvider> filter,
            CallbackInfoReturnable<List<IEntityComponentProvider>> cir
    ) {
        if (SilentVeilConfig.active().jadeBlockPlayers() && entity instanceof Player) {
            cir.setReturnValue(Collections.emptyList());
        }
    }
}
