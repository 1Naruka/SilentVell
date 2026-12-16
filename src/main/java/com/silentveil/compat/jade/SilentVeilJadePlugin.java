package com.silentveil.compat.jade;

import com.silentveil.SilentVeilConfig;
import net.minecraft.world.entity.player.Player;
import snownee.jade.api.EntityAccessor;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.Identifiers;
import snownee.jade.api.WailaPlugin;

@WailaPlugin
public final class SilentVeilJadePlugin implements IWailaPlugin {

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        ClientCallbacks.register(registration);
    }

    // Isolated in a nested class so JadeBeforeRenderCallback's client-only lambda descriptor is never on the plugin class itself.
    private static final class ClientCallbacks {
        private static void register(IWailaClientRegistration registration) {
            registration.addRayTraceCallback(Integer.MAX_VALUE, (hitResult, accessor, originalAccessor) -> {
                if (SilentVeilConfig.active().jadeBlockPlayers()
                        && accessor instanceof EntityAccessor entityAccessor
                        && entityAccessor.getEntity() instanceof Player) {
                    return null;
                }
                return accessor;
            });

            registration.addTooltipCollectedCallback(Integer.MAX_VALUE, (tooltip, accessor) -> {
                SilentVeilConfig.Values cfg = SilentVeilConfig.active();
                if (cfg.jadeBlockPlayers()
                        && accessor instanceof EntityAccessor entityAccessor
                        && entityAccessor.getEntity() instanceof Player) {
                    tooltip.clear();
                    return;
                }
                if (cfg.jadeHidePetOwners()) {
                    tooltip.remove(Identifiers.MC_ANIMAL_OWNER);
                }
                if (cfg.maskPlayerHeads()) {
                    tooltip.remove(Identifiers.MC_PLAYER_HEAD);
                }
            });

            registration.addBeforeRenderCallback(Integer.MIN_VALUE, (tooltip, rect, guiGraphics, accessor, colorSetting) -> {
                if (SilentVeilConfig.active().jadeBlockPlayers()
                        && accessor instanceof EntityAccessor entityAccessor
                        && entityAccessor.getEntity() instanceof Player) {
                    tooltip.clear();
                    return true;
                }
                return false;
            });
        }
    }
}
