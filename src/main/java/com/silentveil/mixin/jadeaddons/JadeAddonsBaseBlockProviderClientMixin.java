package com.silentveil.mixin.jadeaddons;

import com.silentveil.SilentVeilConfig;
import net.minecraft.nbt.CompoundTag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import snownee.jade.addon.mcjty_lib.BaseBlockProvider;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

// BaseBlockProvider.appendTooltip is @OnlyIn(Dist.CLIENT), so this mixin stays client-only.
@Mixin(value = BaseBlockProvider.class, remap = false)
public abstract class JadeAddonsBaseBlockProviderClientMixin {

    @Inject(method = "appendTooltip", at = @At("HEAD"), remap = false)
    private void silentveil$stripOwnerInfoFromTooltipData(
            ITooltip tooltip,
            BlockAccessor accessor,
            IPluginConfig config,
            CallbackInfo ci
    ) {
        if (SilentVeilConfig.active().jadeHideBlockOwners()) {
            CompoundTag data = accessor.getServerData();
            data.remove("SecurityChannel");
            data.remove("OwnerName");
            data.remove("OwnerWarning");
        }
    }
}
