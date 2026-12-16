package com.silentveil.mixin;

import com.silentveil.SilentVeilConfig;
import net.minecraft.nbt.StringTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.FilteredText;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.WrittenBookItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(ServerGamePacketListenerImpl.class)
public abstract class ServerGamePacketListenerImplMixin {

    @Shadow
    public ServerPlayer player;

    @Inject(method = "signBook", at = @At("TAIL"))
    private void silentveil$anonymizeSignedBookAuthor(
            FilteredText title,
            List<FilteredText> pages,
            int slotId,
            CallbackInfo ci
    ) {
        if (!SilentVeilConfig.active().maskSignedBooks()) {
            return;
        }
        ItemStack signedBook = this.player.getInventory().getItem(slotId);
        if (signedBook.is(Items.WRITTEN_BOOK)) {
            signedBook.addTagElement(WrittenBookItem.TAG_AUTHOR, StringTag.valueOf("Unknown"));
        }
    }
}
