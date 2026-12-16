package com.silentveil.mixin;

import com.silentveil.client.OpBypass;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LocalPlayer.class)
public abstract class LocalPlayerMixin {

    // Respawn creates a new LocalPlayer at level 0 without firing setPermissionLevel.
    @Inject(method = "setPermissionLevel", at = @At("TAIL"))
    private void silentveil$onPermissionLevelUpdated(int level, CallbackInfo ci) {
        if ((Object) this == Minecraft.getInstance().player) {
            OpBypass.onPermissionLevelChanged(level);
        }
    }
}
