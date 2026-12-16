package com.silentveil.mixin;

import com.silentveil.SilentVeilConfig;
import com.silentveil.client.OpBypass;
import net.minecraft.client.GuiMessageTag;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.network.chat.Style;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ChatComponent.class)
public abstract class ChatComponentMixin {

    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void silentveil$cancelChatHudRender(
            GuiGraphics guiGraphics,
            int tickCount,
            int mouseX,
            int mouseY,
            CallbackInfo ci
    ) {
        if (SilentVeilConfig.active().lockChat() && !OpBypass.isActive()) {
            ci.cancel();
        }
    }

    @Inject(method = "handleChatQueueClicked", at = @At("HEAD"), cancellable = true)
    private void silentveil$blockChatQueueClick(double mouseX, double mouseY, CallbackInfoReturnable<Boolean> cir) {
        if (SilentVeilConfig.active().lockChat() && !OpBypass.isActive()) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "getClickedComponentStyleAt", at = @At("HEAD"), cancellable = true)
    private void silentveil$blockChatHoverStyle(double mouseX, double mouseY, CallbackInfoReturnable<Style> cir) {
        if (SilentVeilConfig.active().lockChat() && !OpBypass.isActive()) {
            cir.setReturnValue(null);
        }
    }

    @Inject(method = "getMessageTagAt", at = @At("HEAD"), cancellable = true)
    private void silentveil$blockChatTagTooltip(double mouseX, double mouseY, CallbackInfoReturnable<GuiMessageTag> cir) {
        if (SilentVeilConfig.active().lockChat() && !OpBypass.isActive()) {
            cir.setReturnValue(null);
        }
    }
}
