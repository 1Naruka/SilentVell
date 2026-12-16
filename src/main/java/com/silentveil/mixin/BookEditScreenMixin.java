package com.silentveil.mixin;

import com.silentveil.SilentVeilConfig;
import com.silentveil.client.OpBypass;
import net.minecraft.client.gui.screens.inventory.BookEditScreen;
import net.minecraft.nbt.StringTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.WrittenBookItem;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BookEditScreen.class)
public abstract class BookEditScreenMixin {

    @Shadow
    @Final
    private ItemStack book;

    @Inject(method = "updateLocalCopy", at = @At("TAIL"))
    private void silentveil$maskLocalBookAuthorOnSign(boolean publish, CallbackInfo ci) {
        if (publish && SilentVeilConfig.active().maskSignedBooks() && !OpBypass.isActive()) {
            this.book.addTagElement(WrittenBookItem.TAG_AUTHOR, StringTag.valueOf("Unknown"));
        }
    }
}
