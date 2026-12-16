package com.silentveil.mixin.jade;

import com.silentveil.SilentVeilConfig;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import snownee.jade.addon.core.ObjectNameProvider;
import snownee.jade.api.EntityAccessor;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

@Mixin(value = ObjectNameProvider.class, remap = false)
public abstract class JadeObjectNameProviderMixin {

    @Inject(
            method = "appendTooltip(Lsnownee/jade/api/ITooltip;Lsnownee/jade/api/EntityAccessor;Lsnownee/jade/api/config/IPluginConfig;)V",
            at = @At("HEAD"),
            cancellable = true,
            remap = false
    )
    private void silentveil$blockPlayerObjectName(
            ITooltip tooltip,
            EntityAccessor accessor,
            IPluginConfig config,
            CallbackInfo ci
    ) {
        if (SilentVeilConfig.active().jadeBlockPlayers() && accessor.getEntity() instanceof Player) {
            ci.cancel();
        }
    }
}
