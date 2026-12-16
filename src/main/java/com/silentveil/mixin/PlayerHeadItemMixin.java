package com.silentveil.mixin;

import com.silentveil.SilentVeilConfig;
import com.silentveil.client.OpBypass;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PlayerHeadItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerHeadItem.class)
public abstract class PlayerHeadItemMixin {

    @Inject(method = "getName", at = @At("HEAD"), cancellable = true)
    private void silentveil$forceGenericPlayerHeadName(ItemStack stack, CallbackInfoReturnable<Component> cir) {
        if (SilentVeilConfig.active().maskPlayerHeads() && !OpBypass.isActive()) {
            cir.setReturnValue(Component.translatable(((Item) (Object) this).getDescriptionId()));
        }
    }
}
