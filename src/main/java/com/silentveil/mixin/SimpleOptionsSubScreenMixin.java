package com.silentveil.mixin;

import com.silentveil.SilentVeilConfig;
import com.silentveil.client.OpBypass;
import net.minecraft.client.Options;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.OptionsList;
import net.minecraft.client.gui.screens.ChatOptionsScreen;
import net.minecraft.client.gui.screens.OptionsSubScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.SimpleOptionsSubScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SimpleOptionsSubScreen.class)
public abstract class SimpleOptionsSubScreenMixin extends OptionsSubScreen {

    @Shadow
    protected OptionsList list;

    @Unique
    private AbstractWidget silentveil$chatVisibilityWidget;

    @Unique
    private boolean silentveil$lockedWidget;

    protected SimpleOptionsSubScreenMixin(Screen lastScreen, Options options, Component title) {
        super(lastScreen, options, title);
    }

    @Unique
    private void silentveil$syncChatVisibilityWidget() {
        if (this.silentveil$chatVisibilityWidget == null && this.list != null) {
            this.silentveil$chatVisibilityWidget = this.list.findOption(this.options.chatVisibility());
        }
        if (this.silentveil$chatVisibilityWidget == null) {
            return;
        }
        if (SilentVeilConfig.active().lockChat() && !OpBypass.isActive()) {
            this.silentveil$chatVisibilityWidget.active = false;
            this.silentveil$lockedWidget = true;
        } else if (this.silentveil$lockedWidget) {
            this.silentveil$chatVisibilityWidget.active = true;
            this.silentveil$lockedWidget = false;
        }
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void silentveil$lockChatVisibilityOnInit(CallbackInfo ci) {
        this.silentveil$chatVisibilityWidget = null;
        this.silentveil$lockedWidget = false;
        if ((Object) this instanceof ChatOptionsScreen || this.list != null) {
            this.silentveil$syncChatVisibilityWidget();
        }
    }

    @Inject(method = "render", at = @At("HEAD"))
    private void silentveil$lockChatVisibilityOnRender(
            GuiGraphics guiGraphics,
            int mouseX,
            int mouseY,
            float partialTick,
            CallbackInfo ci
    ) {
        if (this.silentveil$chatVisibilityWidget != null) {
            this.silentveil$syncChatVisibilityWidget();
        }
    }
}
