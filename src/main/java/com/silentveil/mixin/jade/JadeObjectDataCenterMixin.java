package com.silentveil.mixin.jade;

import com.silentveil.SilentVeilConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import snownee.jade.api.Accessor;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.EntityAccessor;
import snownee.jade.impl.ObjectDataCenter;
import snownee.jade.overlay.WailaTickHandler;

@Mixin(value = ObjectDataCenter.class, remap = false)
public abstract class JadeObjectDataCenterMixin {

    @ModifyVariable(method = "set", at = @At("HEAD"), argsOnly = true, remap = false)
    private static Accessor<?> silentveil$nullOutPlayerAccessor(Accessor<?> accessor) {
        if (SilentVeilConfig.active().jadeBlockPlayers()
                && accessor instanceof EntityAccessor entityAccessor
                && entityAccessor.getEntity() instanceof Player) {
            WailaTickHandler.instance().tooltipRenderer = null;
            return null;
        }
        return accessor;
    }

    @Inject(method = "setServerData", at = @At("HEAD"), cancellable = true, remap = false)
    private static void silentveil$filterPlayerAndOwnerServerData(CompoundTag tag, CallbackInfo ci) {
        SilentVeilConfig.Values cfg = SilentVeilConfig.active();
        Accessor<?> current = ObjectDataCenter.get();
        if (cfg.jadeBlockPlayers()) {
            if (current instanceof EntityAccessor entityAccessor && entityAccessor.getEntity() instanceof Player) {
                WailaTickHandler.instance().tooltipRenderer = null;
                ci.cancel();
                return;
            }
            if (tag != null && tag.contains("WailaEntityID")) {
                Minecraft mc = Minecraft.getInstance();
                if (mc.level != null) {
                    Entity entity = mc.level.getEntity(tag.getInt("WailaEntityID"));
                    if (entity instanceof Player) {
                        WailaTickHandler.instance().tooltipRenderer = null;
                        ci.cancel();
                        return;
                    }
                }
            }
        }
        if (tag == null) {
            return;
        }
        if (current instanceof BlockAccessor || tag.contains("SecurityChannel")) {
            if (cfg.jadeHideBlockOwners()) {
                tag.remove("SecurityChannel");
                tag.remove("OwnerName");
                tag.remove("OwnerWarning");
            }
        } else if (cfg.jadeHidePetOwners()) {
            tag.remove("OwnerName");
        }
    }
}
