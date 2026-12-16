package com.silentveil.network;

import com.silentveil.SilentVeilConfig;
import com.silentveil.client.ClientEvents;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public final class SyncConfigPacket {
    private final SilentVeilConfig.Values values;

    public SyncConfigPacket(SilentVeilConfig.Values values) {
        this.values = values;
    }

    public static void encode(SyncConfigPacket packet, FriendlyByteBuf buf) {
        packet.values.encode(buf);
    }

    public static SyncConfigPacket decode(FriendlyByteBuf buf) {
        return new SyncConfigPacket(SilentVeilConfig.Values.decode(buf));
    }

    public static void handle(SyncConfigPacket packet, Supplier<NetworkEvent.Context> ctxSupplier) {
        NetworkEvent.Context ctx = ctxSupplier.get();
        ctx.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(
                Dist.CLIENT,
                () -> () -> ClientEvents.applySyncedConfig(packet.values)
        ));
        ctx.setPacketHandled(true);
    }
}
