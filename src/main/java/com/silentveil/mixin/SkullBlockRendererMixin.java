package com.silentveil.mixin;

import com.mojang.authlib.GameProfile;
import com.silentveil.SilentVeilConfig;
import com.silentveil.client.OpBypass;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.SkullBlockRenderer;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.world.level.block.SkullBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import javax.annotation.Nullable;

@Mixin(SkullBlockRenderer.class)
public abstract class SkullBlockRendererMixin {

    @Inject(method = "getRenderType", at = @At("HEAD"), cancellable = true)
    private static void silentveil$forceDefaultPlayerHeadSkin(
            SkullBlock.Type skullType,
            @Nullable GameProfile gameProfile,
            CallbackInfoReturnable<RenderType> cir
    ) {
        if (skullType == SkullBlock.Types.PLAYER && SilentVeilConfig.active().maskPlayerHeads() && !OpBypass.isActive()) {
            cir.setReturnValue(RenderType.entityCutoutNoCullZOffset(DefaultPlayerSkin.getDefaultSkin()));
        }
    }
}
