package com.silentveil.mixin.jadeaddons;

import com.silentveil.SilentVeilConfig;
import net.minecraft.nbt.CompoundTag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import snownee.jade.addon.mcjty_lib.BaseBlockProvider;
import snownee.jade.api.BlockAccessor;

@Mixin(value = BaseBlockProvider.class, remap = false)
public abstract class JadeAddonsBaseBlockProviderServerMixin {

    @Inject(
            method = "appendServerData(Lnet/minecraft/nbt/CompoundTag;Lsnownee/jade/api/BlockAccessor;)V",
            at = @At("TAIL"),
            remap = false
    )
    private void silentveil$stripOwnerInfoFromServerData(CompoundTag data, BlockAccessor accessor, CallbackInfo ci) {
        if (SilentVeilConfig.active().jadeHideBlockOwners()) {
            data.remove("SecurityChannel");
            data.remove("OwnerName");
            data.remove("OwnerWarning");
        }
    }
}
