package com.silentveil.mixin.jade;

import com.silentveil.SilentVeilConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import snownee.jade.util.CommonProxy;

import java.util.UUID;

@Mixin(value = CommonProxy.class, remap = false)
public abstract class JadeCommonProxyMixin {

    @Inject(method = "getLastKnownUsername", at = @At("HEAD"), cancellable = true, remap = false)
    private static void silentveil$blockUsernameResolution(UUID uuid, CallbackInfoReturnable<String> cir) {
        SilentVeilConfig.Values cfg = SilentVeilConfig.active();
        if (cfg.jadeHidePetOwners() && cfg.maskPlayerHeads()) {
            cir.setReturnValue(null);
        }
    }
}
