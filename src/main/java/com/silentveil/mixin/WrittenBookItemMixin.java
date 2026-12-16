package com.silentveil.mixin;

import com.silentveil.SilentVeilConfig;
import com.silentveil.client.OpBypass;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.StringUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.WrittenBookItem;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import javax.annotation.Nullable;
import java.util.List;

@Mixin(WrittenBookItem.class)
public abstract class WrittenBookItemMixin {

    @Inject(method = "appendHoverText", at = @At("HEAD"), cancellable = true)
    private void silentveil$maskWrittenBookAuthor(
            ItemStack stack,
            @Nullable Level level,
            List<Component> tooltipComponents,
            TooltipFlag isAdvanced,
            CallbackInfo ci
    ) {
        if (SilentVeilConfig.active().maskSignedBooks() && !OpBypass.isActive()) {
            if (stack.hasTag()) {
                CompoundTag tag = stack.getTag();
                if (tag != null) {
                    String author = tag.getString(WrittenBookItem.TAG_AUTHOR);
                    if (!StringUtil.isNullOrEmpty(author)) {
                        tooltipComponents.add(
                                Component.translatable("book.byAuthor", Component.translatable("silentveil.book.unknown_author"))
                                        .withStyle(ChatFormatting.GRAY)
                        );
                    }
                    tooltipComponents.add(
                            Component.translatable("book.generation." + tag.getInt(WrittenBookItem.TAG_GENERATION))
                                    .withStyle(ChatFormatting.GRAY)
                    );
                }
            }
            ci.cancel();
        }
    }
}
