package com.silentveil.mixin;

import com.silentveil.SilentVeilConfig;
import com.silentveil.client.OpBypass;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.layouts.LayoutElement;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(PauseScreen.class)
public abstract class PauseScreenMixin extends Screen {

    @Shadow
    @Final
    private static Component OPTIONS;

    @Shadow
    @Final
    private static Component PLAYER_REPORTING;

    @Shadow
    @Final
    private static int BUTTON_WIDTH_FULL;

    protected PauseScreenMixin(Component title) {
        super(title);
    }

    @Unique
    private boolean silentveil$isPlayerReportingSlotActive() {
        return this.minecraft == null
                || !this.minecraft.hasSingleplayerServer()
                || (this.minecraft.getSingleplayerServer() != null
                        && this.minecraft.getSingleplayerServer().isPublished());
    }

    @Redirect(
            method = "createPauseMenu",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/layouts/GridLayout$RowHelper;addChild(Lnet/minecraft/client/gui/layouts/LayoutElement;)Lnet/minecraft/client/gui/layouts/LayoutElement;"
            )
    )
    private <T extends LayoutElement> T silentveil$removePlayerReportingAndKeepGridAligned(
            GridLayout.RowHelper rowHelper,
            T child
    ) {
        if (SilentVeilConfig.active().blockSocialAndReporting() && !OpBypass.isActive() && child instanceof Button button) {
            Component message = button.getMessage();
            if (PLAYER_REPORTING.equals(message)) {
                return child;
            }
            if (OPTIONS.equals(message) && this.silentveil$isPlayerReportingSlotActive()) {
                button.setWidth(BUTTON_WIDTH_FULL);
                return rowHelper.addChild(child, 2);
            }
        }
        return rowHelper.addChild(child);
    }
}
