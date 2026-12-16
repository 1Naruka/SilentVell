package com.silentveil.mixin.jade;

import com.silentveil.SilentVeilConfig;
import net.minecraft.nbt.CompoundTag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import snownee.jade.addon.vanilla.AnimalOwnerProvider;
import snownee.jade.api.EntityAccessor;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

@Mixin(value = AnimalOwnerProvider.class, remap = false)
public abstract class JadeAnimalOwnerProviderMixin {

    @Inject(method = "appendTooltip", at = @At("HEAD"), cancellable = true, remap = false)
    private void silentveil$blockAnimalOwnerTooltip(
            ITooltip tooltip,
            EntityAccessor accessor,
            IPluginConfig config,
            CallbackInfo ci
    ) {
        if (SilentVeilConfig.active().jadeHidePetOwners()) {
            ci.cancel();
        }
    }

    @Inject(
            method = "appendServerData(Lnet/minecraft/nbt/CompoundTag;Lsnownee/jade/api/EntityAccessor;)V",
            at = @At("HEAD"),
            cancellable = true,
            remap = false
    )
    private void silentveil$blockAnimalOwnerServerData(CompoundTag data, EntityAccessor accessor, CallbackInfo ci) {
        if (SilentVeilConfig.active().jadeHidePetOwners()) {
            ci.cancel();
        }
    }
}
