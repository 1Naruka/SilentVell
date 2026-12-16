package com.silentveil.mixin;

import com.silentveil.SilentVeilConfig;
import com.silentveil.client.OpBypass;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(KeyMapping.class)
public abstract class KeyMappingMixin {

    @Shadow
    boolean isDown;

    @Shadow
    private int clickCount;

    @Unique
    private boolean silentveil$isBlockedLockedKey() {
        if (OpBypass.isActive()) {
            return false;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.options == null) {
            return false;
        }
        SilentVeilConfig.Values cfg = SilentVeilConfig.active();
        Object self = this;
        return (cfg.blockTabList() && self == mc.options.keyPlayerList)
                || (cfg.blockSocialAndReporting() && self == mc.options.keySocialInteractions);
    }

    @Inject(method = "isDown", at = @At("HEAD"), cancellable = true)
    private void silentveil$blockKeyDown(CallbackInfoReturnable<Boolean> cir) {
        if (this.silentveil$isBlockedLockedKey()) {
            this.isDown = false;
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "consumeClick", at = @At("HEAD"), cancellable = true)
    private void silentveil$blockKeyConsumeClick(CallbackInfoReturnable<Boolean> cir) {
        if (this.silentveil$isBlockedLockedKey()) {
            this.clickCount = 0;
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "setDown", at = @At("HEAD"), cancellable = true)
    private void silentveil$blockKeySetDown(boolean value, CallbackInfo ci) {
        if (value && this.silentveil$isBlockedLockedKey()) {
            this.isDown = false;
            ci.cancel();
        }
    }
}
