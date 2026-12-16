package com.silentveil.network;

import com.silentveil.SilentVeil;
import com.silentveil.SilentVeilConfig;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.Optional;

public final class SilentVeilNetwork {
    private static final String PROTOCOL = "1";
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(SilentVeil.MOD_ID, "sync"),
            () -> PROTOCOL,
            v -> true,
            v -> true
    );

    private SilentVeilNetwork() {
    }

    public static void register() {
        CHANNEL.registerMessage(
                0,
                SyncConfigPacket.class,
                SyncConfigPacket::encode,
                SyncConfigPacket::decode,
                SyncConfigPacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_CLIENT)
        );
    }

    public static void syncTo(ServerPlayer player) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new SyncConfigPacket(SilentVeilConfig.local()));
    }

    public static void syncToAll() {
        CHANNEL.send(PacketDistributor.ALL.noArg(), new SyncConfigPacket(SilentVeilConfig.local()));
    }
}
