package com.silentveil.mixin.jade;

import com.silentveil.SilentVeilConfig;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import snownee.jade.overlay.RayTracing;

@Mixin(value = RayTracing.class, remap = false)
public abstract class JadeRayTracingMixin {

    @Shadow
    private HitResult target;

    @Inject(method = "canBeTarget", at = @At("HEAD"), cancellable = true, remap = false)
    private void silentveil$rejectPlayerTarget(Entity targetEntity, Entity viewEntity, CallbackInfoReturnable<Boolean> cir) {
        if (SilentVeilConfig.active().jadeBlockPlayers() && targetEntity instanceof Player) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "getEntityHitResult", at = @At("RETURN"), cancellable = true, remap = false)
    private static void silentveil$rejectPlayerEntityHit(CallbackInfoReturnable<EntityHitResult> cir) {
        EntityHitResult result = cir.getReturnValue();
        if (SilentVeilConfig.active().jadeBlockPlayers() && result != null && result.getEntity() instanceof Player) {
            cir.setReturnValue(null);
        }
    }

    @Inject(method = "rayTrace", at = @At("RETURN"), cancellable = true, remap = false)
    private void silentveil$rejectPlayerRayTrace(Entity entity, double playerReach, CallbackInfoReturnable<HitResult> cir) {
        HitResult result = cir.getReturnValue();
        if (SilentVeilConfig.active().jadeBlockPlayers() && result instanceof EntityHitResult entityHit && entityHit.getEntity() instanceof Player) {
            cir.setReturnValue(null);
        }
    }

    @Inject(method = "fire", at = @At("TAIL"), remap = false)
    private void silentveil$clearPlayerTargetAfterFire(CallbackInfo ci) {
        if (SilentVeilConfig.active().jadeBlockPlayers() && this.target instanceof EntityHitResult entityHit && entityHit.getEntity() instanceof Player) {
            this.target = null;
        }
    }
}
