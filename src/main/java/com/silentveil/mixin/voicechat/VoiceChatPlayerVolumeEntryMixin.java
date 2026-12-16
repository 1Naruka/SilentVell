package com.silentveil.mixin.voicechat;

import com.silentveil.SilentVeilConfig;
import com.silentveil.client.OpBypass;
import com.silentveil.client.RecentVoices;
import com.silentveil.client.VoiceMaskUi;
import com.silentveil.compat.voicechat.AnonymousVolumeScreen;
import com.silentveil.compat.voicechat.VoiceChatCompat;
import com.silentveil.compat.voicechat.VolumeEntryState;
import de.maxhenkel.voicechat.gui.AbstractWidgetHelper;
import de.maxhenkel.voicechat.gui.volume.AdjustVolumeSlider;
import de.maxhenkel.voicechat.gui.volume.AdjustVolumesScreen;
import de.maxhenkel.voicechat.gui.volume.PlayerVolumeEntry;
import de.maxhenkel.voicechat.gui.volume.VolumeEntry;
import de.maxhenkel.voicechat.voice.common.PlayerState;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import javax.annotation.Nullable;
import java.util.UUID;

@Mixin(value = PlayerVolumeEntry.class, remap = false)
public abstract class VoiceChatPlayerVolumeEntryMixin extends VolumeEntry implements VolumeEntryState {

    @Unique
    private static final int SV_SKIN_SIZE = 24;
    @Unique
    private static final int SV_PADDING = 4;
    @Unique
    private static final int SV_NAME_COLOR = 0xFFFFFFFF;
    @Unique
    private static final int SV_TALKING_COLOR = 0xFF55FF55;
    @Unique
    private static final Component SV_TALKING_BADGE =
            Component.translatable("silentveil.voice.talking").withStyle(ChatFormatting.GREEN);
    @Unique
    private static final Component SV_AHEAD_LABEL =
            Component.translatable("silentveil.voice.ahead");

    @Shadow
    @Final
    protected PlayerState state;

    protected VoiceChatPlayerVolumeEntryMixin(AdjustVolumesScreen screen, AdjustVolumeSlider.AdjustVolumeEntry entry) {
        super(screen, entry);
    }

    @Override
    @Nullable
    public PlayerState silentveil$getPlayerState() {
        return this.state;
    }

    @Inject(method = "renderElement", at = @At("HEAD"), cancellable = true, remap = false)
    private void silentveil$renderMaskedPlayerVolumeEntry(
            GuiGraphics guiGraphics,
            int index,
            int top,
            int left,
            int width,
            int height,
            int mouseX,
            int mouseY,
            boolean hovered,
            float delta,
            int skinX,
            int skinY,
            int textX,
            int textY,
            CallbackInfo ci
    ) {
        if (!SilentVeilConfig.active().svcAnonymousVolumes() || OpBypass.isActive() || this.state == null) {
            return;
        }

        UUID uuid = this.state.getUuid();
        UUID aimedUuid = ((AnonymousVolumeScreen) this.screen).silentveil$getAimedPlayerUuid();
        boolean isAimed = uuid.equals(aimedUuid);
        boolean isTalking = VoiceChatCompat.isTalking(uuid);

        VoiceMaskUi.drawAvatar(guiGraphics, skinX, skinY, SV_SKIN_SIZE, isTalking);

        Component displayName = isAimed ? SV_AHEAD_LABEL : RecentVoices.labelOf(uuid);

        int sliderLeft = left + width - this.volumeSlider.getWidth() - SV_PADDING;
        int maxTextX = Math.max(textX + 10, sliderLeft - SV_PADDING);
        int maxTextWidth = maxTextX - textX;
        int lineHeight = this.minecraft.font.lineHeight;

        if (isTalking) {
            int nameY = top + (height - (lineHeight * 2 + 1)) / 2;
            this.silentveil$drawTextInBounds(guiGraphics, displayName, textX, nameY, maxTextX, maxTextWidth, SV_NAME_COLOR);
            this.silentveil$drawTextInBounds(guiGraphics, SV_TALKING_BADGE, textX, nameY + lineHeight + 1, maxTextX, maxTextWidth, SV_TALKING_COLOR);
        } else {
            this.silentveil$drawTextInBounds(guiGraphics, displayName, textX, textY, maxTextX, maxTextWidth, SV_NAME_COLOR);
        }

        ci.cancel();
    }

    @Unique
    private void silentveil$drawTextInBounds(
            GuiGraphics guiGraphics,
            Component text,
            int x,
            int y,
            int maxX,
            int maxWidth,
            int color
    ) {
        if (this.minecraft.font.width(text) > maxWidth) {
            AbstractWidgetHelper.renderScrollingText(
                    guiGraphics,
                    this.minecraft.font,
                    text,
                    x,
                    y,
                    maxX,
                    y + this.minecraft.font.lineHeight,
                    color
            );
        } else {
            guiGraphics.drawString(this.minecraft.font, text, x, y, color, false);
        }
    }
}
