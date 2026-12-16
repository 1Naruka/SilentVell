package com.silentveil.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.silentveil.SilentVeilConfig;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityRenderer.class)
public abstract class EntityRendererMixin<T extends Entity> {

    @Inject(method = "shouldShowName", at = @At("HEAD"), cancellable = true)
    private void silentveil$hidePlayerShouldShowName(T entity, CallbackInfoReturnable<Boolean> cir) {
        if (SilentVeilConfig.active().hideNametags() && entity instanceof Player) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "renderNameTag", at = @At("HEAD"), cancellable = true)
    private void silentveil$cancelPlayerRenderNameTag(
            T entity,
            Component displayName,
            PoseStack poseStack,
            MultiBufferSource buffer,
            int packedLight,
            CallbackInfo ci
    ) {
        if (SilentVeilConfig.active().hideNametags() && entity instanceof Player) {
            ci.cancel();
        }
    }
}
