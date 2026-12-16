package com.silentveil.mixin;

import com.silentveil.SilentVeilConfig;
import com.silentveil.client.OpBypass;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.CommandSuggestions;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ChatScreen.class)
public abstract class ChatScreenMixin extends Screen {

    @Shadow
    protected EditBox input;

    @Shadow
    private CommandSuggestions commandSuggestions;

    @Unique
    private boolean silentveil$inputLocked;

    protected ChatScreenMixin(Component title) {
        super(title);
    }

    @Unique
    private static boolean silentveil$isChatLocked() {
        return SilentVeilConfig.active().lockChat() && !OpBypass.isActive();
    }

    @Unique
    private void silentveil$syncInputLockState() {
        if (this.input == null) {
            return;
        }
        if (silentveil$isChatLocked()) {
            this.silentveil$inputLocked = true;
            if (!this.input.getValue().isEmpty()) {
                this.input.setValue("");
            }
            this.input.setEditable(false);
            this.input.setVisible(false);
            this.input.active = false;
            this.input.setCanLoseFocus(true);
            this.input.setFocused(false);
            if (this.getFocused() == this.input) {
                this.setFocused(null);
            }
            if (this.commandSuggestions != null) {
                this.commandSuggestions.setAllowSuggestions(false);
                this.commandSuggestions.hide();
            }
        } else if (this.silentveil$inputLocked) {
            this.silentveil$inputLocked = false;
            this.input.setVisible(true);
            this.input.setEditable(true);
            this.input.active = true;
            this.input.setCanLoseFocus(false);
            if (this.commandSuggestions != null) {
                this.commandSuggestions.setAllowSuggestions(true);
            }
        }
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void silentveil$hideInputOnInit(CallbackInfo ci) {
        this.silentveil$inputLocked = false;
        this.silentveil$syncInputLockState();
    }

    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void silentveil$blockInputTick(CallbackInfo ci) {
        this.silentveil$syncInputLockState();
        if (silentveil$isChatLocked()) {
            ci.cancel();
        }
    }

    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void silentveil$renderWithoutChatInput(
            GuiGraphics guiGraphics,
            int mouseX,
            int mouseY,
            float partialTick,
            CallbackInfo ci
    ) {
        this.silentveil$syncInputLockState();
        if (silentveil$isChatLocked()) {
            // Draw child widgets (e.g. Leave Bed) without the chat bar.
            super.render(guiGraphics, mouseX, mouseY, partialTick);
            ci.cancel();
        }
    }

    @Inject(method = "handleChatInput", at = @At("HEAD"), cancellable = true)
    private void silentveil$blockChatSubmission(String inputText, boolean addToRecentChat, CallbackInfoReturnable<Boolean> cir) {
        if (silentveil$isChatLocked()) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
    private void silentveil$blockChatKeys(int keyCode, int scanCode, int modifiers, CallbackInfoReturnable<Boolean> cir) {
        if (silentveil$isChatLocked()) {
            this.silentveil$syncInputLockState();
            if (keyCode == GLFW.GLFW_KEY_ENTER || keyCode == GLFW.GLFW_KEY_KP_ENTER) {
                cir.setReturnValue(true);
                return;
            }
            cir.setReturnValue(super.keyPressed(keyCode, scanCode, modifiers));
        }
    }

    @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    private void silentveil$allowScreenWidgetsOnlyOnClick(
            double mouseX,
            double mouseY,
            int button,
            CallbackInfoReturnable<Boolean> cir
    ) {
        if (silentveil$isChatLocked()) {
            this.silentveil$syncInputLockState();
            cir.setReturnValue(super.mouseClicked(mouseX, mouseY, button));
        }
    }

    @Inject(method = "mouseScrolled", at = @At("HEAD"), cancellable = true)
    private void silentveil$blockChatScroll(double mouseX, double mouseY, double delta, CallbackInfoReturnable<Boolean> cir) {
        if (silentveil$isChatLocked()) {
            cir.setReturnValue(false);
        }
    }
}
