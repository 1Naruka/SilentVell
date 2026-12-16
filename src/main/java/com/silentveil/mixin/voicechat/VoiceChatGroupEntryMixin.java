package com.silentveil.mixin.voicechat;

import com.silentveil.SilentVeilConfig;
import com.silentveil.client.OpBypass;
import com.silentveil.client.RecentVoices;
import com.silentveil.client.VoiceMaskUi;
import com.silentveil.compat.voicechat.VoiceChatCompat;
import de.maxhenkel.voicechat.gui.group.GroupEntry;
import de.maxhenkel.voicechat.gui.volume.AdjustVolumeSlider;
import de.maxhenkel.voicechat.gui.widgets.ListScreenEntryBase;
import de.maxhenkel.voicechat.voice.common.PlayerState;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.UUID;

@Mixin(value = GroupEntry.class, remap = false)
public abstract class VoiceChatGroupEntryMixin extends ListScreenEntryBase<GroupEntry> {

    @Unique
    private static final int SV_PADDING = 4;
    @Unique
    private static final int SV_BG_FILL = 0xFF4A4A4A;
    @Unique
    private static final int SV_NAME_COLOR = 0xFFFFFFFF;

    @Shadow
    @Final
    protected static ResourceLocation TALK_OUTLINE;

    @Shadow
    @Final
    protected static ResourceLocation SPEAKER_OFF;

    @Shadow
    @Final
    protected Minecraft minecraft;

    @Shadow
    protected PlayerState state;

    @Shadow
    @Final
    protected AdjustVolumeSlider volumeSlider;

    @Inject(method = "render", at = @At("HEAD"), cancellable = true, remap = true)
    private void silentveil$renderMaskedGroupEntry(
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
            CallbackInfo ci
    ) {
        if (!SilentVeilConfig.active().svcHideGroupHud() || OpBypass.isActive() || this.state == null) {
            return;
        }
        UUID uuid = this.state.getUuid();
        if (VoiceChatCompat.isOwnUuid(uuid)) {
            return;
        }

        guiGraphics.fill(left, top, left + width, top + height, SV_BG_FILL);

        guiGraphics.pose().pushPose();
        int outlineSize = height - SV_PADDING * 2;
        guiGraphics.pose().translate(left + SV_PADDING, top + SV_PADDING, 0D);
        float scale = outlineSize / 10F;
        guiGraphics.pose().scale(scale, scale, scale);

        boolean disabled = VoiceChatCompat.isStateDisabled(this.state);
        boolean talking = !disabled && VoiceChatCompat.isTalking(uuid);

        if (talking) {
            guiGraphics.blit(TALK_OUTLINE, 0, 0, 0, 0, 10, 10, 16, 16);
        }

        VoiceMaskUi.drawAvatar(guiGraphics, 1, 1, 8, 8);

        if (disabled) {
            guiGraphics.pose().pushPose();
            guiGraphics.pose().translate(1D, 1D, 0D);
            guiGraphics.pose().scale(0.5F, 0.5F, 1F);
            guiGraphics.blit(SPEAKER_OFF, 0, 0, 0, 0, 16, 16, 16, 16);
            guiGraphics.pose().popPose();
        }
        guiGraphics.pose().popPose();

        Component displayName = talking
                ? RecentVoices.labelOf(uuid).append(Component.literal(" *").withStyle(ChatFormatting.GREEN))
                : RecentVoices.labelOf(uuid);

        guiGraphics.drawString(
                this.minecraft.font,
                displayName,
                left + SV_PADDING + outlineSize + SV_PADDING,
                top + height / 2 - this.minecraft.font.lineHeight / 2,
                SV_NAME_COLOR,
                false
        );

        if (hovered) {
            int availableSliderWidth = width - (SV_PADDING + outlineSize + SV_PADDING + this.minecraft.font.width(displayName) + SV_PADDING * 2);
            this.volumeSlider.setWidth(Math.max(40, Math.min(availableSliderWidth, 100)));
            this.volumeSlider.setPosition(left + (width - this.volumeSlider.getWidth() - SV_PADDING), top + (height - this.volumeSlider.getHeight()) / 2);
            this.volumeSlider.render(guiGraphics, mouseX, mouseY, delta);
        }

        ci.cancel();
    }
}
