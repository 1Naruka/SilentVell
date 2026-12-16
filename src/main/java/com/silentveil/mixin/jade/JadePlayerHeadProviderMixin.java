package com.silentveil.mixin.jade;

import com.silentveil.SilentVeilConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import snownee.jade.addon.vanilla.PlayerHeadProvider;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

@Mixin(value = PlayerHeadProvider.class, remap = false)
public abstract class JadePlayerHeadProviderMixin {

    @Inject(method = "appendTooltip", at = @At("HEAD"), cancellable = true, remap = false)
    private void silentveil$blockPlayerHeadNameLeak(
            ITooltip tooltip,
            BlockAccessor accessor,
            IPluginConfig config,
            CallbackInfo ci
    ) {
        if (SilentVeilConfig.active().maskPlayerHeads()) {
            ci.cancel();
        }
    }
}
