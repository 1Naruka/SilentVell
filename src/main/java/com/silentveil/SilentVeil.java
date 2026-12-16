package com.silentveil;

import com.silentveil.client.ClientEvents;
import com.silentveil.network.SilentVeilNetwork;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.config.ModConfigEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.server.ServerLifecycleHooks;

@Mod(SilentVeil.MOD_ID)
public final class SilentVeil {
    public static final String MOD_ID = "silentveil";

    public SilentVeil() {
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, SilentVeilConfig.SPEC);
        SilentVeilNetwork.register();

        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        modBus.addListener(this::onConfigLoading);
        modBus.addListener(this::onConfigReloading);

        MinecraftForge.EVENT_BUS.addListener(this::onPlayerLoggedIn);
    }

    private void onConfigLoading(ModConfigEvent.Loading event) {
        if (event.getConfig().getSpec() != SilentVeilConfig.SPEC) {
            return;
        }
        SilentVeilConfig.reloadLocal();
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientEvents.onLocalConfigChanged());
    }

    private void onConfigReloading(ModConfigEvent.Reloading event) {
        if (event.getConfig().getSpec() != SilentVeilConfig.SPEC) {
            return;
        }
        SilentVeilConfig.reloadLocal();
        if (ServerLifecycleHooks.getCurrentServer() != null) {
            SilentVeilNetwork.syncToAll();
        }
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientEvents.onLocalConfigChanged());
    }

    private void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            SilentVeilNetwork.syncTo(player);
        }
    }
}
