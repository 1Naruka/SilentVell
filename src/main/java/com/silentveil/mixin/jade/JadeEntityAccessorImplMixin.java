package com.silentveil.mixin.jade;

import com.silentveil.SilentVeilConfig;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import snownee.jade.impl.EntityAccessorImpl;

@Mixin(value = EntityAccessorImpl.class, remap = false)
public abstract class JadeEntityAccessorImplMixin {

    @Shadow
    public abstract Entity getEntity();

    @Inject(method = "verifyData", at = @At("HEAD"), cancellable = true, remap = false)
    private void silentveil$rejectVerifyDataForPlayers(CompoundTag data, CallbackInfoReturnable<Boolean> cir) {
        if (SilentVeilConfig.active().jadeBlockPlayers() && this.getEntity() instanceof Player) {
            cir.setReturnValue(false);
        }
    }
}
