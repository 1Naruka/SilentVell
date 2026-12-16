package com.silentveil.mixin.voicechat;

import com.mojang.blaze3d.systems.RenderSystem;
import com.silentveil.SilentVeilConfig;
import com.silentveil.client.OpBypass;
import com.silentveil.client.RecentVoices;
import com.silentveil.client.VoiceMaskUi;
import com.silentveil.compat.voicechat.VoiceChatCompat;
import de.maxhenkel.voicechat.gui.GameProfileUtils;
import de.maxhenkel.voicechat.gui.GroupType;
import de.maxhenkel.voicechat.gui.group.JoinGroupEntry;
import de.maxhenkel.voicechat.gui.widgets.ListScreenBase;
import de.maxhenkel.voicechat.gui.widgets.ListScreenEntryBase;
import de.maxhenkel.voicechat.voice.common.PlayerState;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;

@Mixin(value = JoinGroupEntry.class, remap = false)
public abstract class VoiceChatJoinGroupEntryMixin extends ListScreenEntryBase<JoinGroupEntry> {

    @Unique
    private static final int SV_SKIN_SIZE = 12;
    @Unique
    private static final int SV_PADDING = 4;
    @Unique
    private static final int SV_BG_FILL = 0xFF4A4A4A;
    @Unique
    private static final int SV_BG_FILL_SELECTED = 0xFF5A5A5A;
    @Unique
    private static final int SV_NAME_COLOR = 0xFFFFFFFF;

    @Shadow
    @Final
    protected static ResourceLocation LOCK;

    @Shadow
    @Final
    protected static Component GROUP_MEMBERS;

    @Shadow
    @Final
    protected static Component NO_GROUP_MEMBERS;

    @Shadow
    @Final
    protected ListScreenBase parent;

    @Shadow
    @Final
    protected Minecraft minecraft;

    @Shadow
    @Final
    protected JoinGroupEntry.Group group;

    @Inject(method = "render", at = @At("HEAD"), cancellable = true, remap = true)
    private void silentveil$renderMaskedJoinGroupEntry(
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
        if (!SilentVeilConfig.active().svcHideGroupHud() || OpBypass.isActive()) {
            return;
        }

        guiGraphics.fill(left, top, left + width, top + height, hovered ? SV_BG_FILL_SELECTED : SV_BG_FILL);

        boolean hasPassword = this.group.getGroup().hasPassword();
        if (hasPassword) {
            guiGraphics.pose().pushPose();
            guiGraphics.pose().translate(left + SV_PADDING, top + height / 2F - 8F, 0F);
            guiGraphics.pose().scale(16F / 12F, 16F / 12F, 1F);
            guiGraphics.blit(LOCK, 0, 0, 0, 0, 12, 12, 16, 16);
            guiGraphics.pose().popPose();
        }

        MutableComponent groupName = Component.literal(this.group.getGroup().getName());
        guiGraphics.drawString(
                this.minecraft.font,
                groupName,
                left + SV_PADDING + (hasPassword ? 16 + SV_PADDING : 0),
                top + height / 2 - this.minecraft.font.lineHeight / 2,
                SV_NAME_COLOR,
                false
        );

        int textWidth = this.minecraft.font.width(groupName) + (hasPassword ? 16 + SV_PADDING : 0);
        int headsPerRow = (width - (SV_PADDING + textWidth + SV_PADDING * 2)) / (SV_SKIN_SIZE + 1);
        int rows = 2;

        List<PlayerState> members = this.group.getMembers();
        for (int i = 0; i < members.size(); i++) {
            if (i >= headsPerRow * rows) {
                break;
            }
            PlayerState state = members.get(i);
            int headXIndex = i / rows;
            int headYIndex = i % rows;

            int headPosX = left + width - SV_SKIN_SIZE - SV_PADDING - headXIndex * (SV_SKIN_SIZE + 1);
            int headPosY = top + height / 2 - ((SV_SKIN_SIZE * 2 + 2) / 2) + ((SV_SKIN_SIZE * 2 + 2) / 2) * headYIndex;

            guiGraphics.pose().pushPose();
            guiGraphics.pose().translate(headPosX, headPosY, 0);
            float scale = (float) SV_SKIN_SIZE / 8F;
            guiGraphics.pose().scale(scale, scale, scale);
            if (VoiceChatCompat.isOwnUuid(state.getUuid())) {
                ResourceLocation skin = GameProfileUtils.getSkin(state.getUuid());
                guiGraphics.blit(skin, 0, 0, 8, 8, 8, 8, 64, 64);
                RenderSystem.enableBlend();
                guiGraphics.blit(skin, 0, 0, 40, 8, 8, 8, 64, 64);
                RenderSystem.disableBlend();
            } else {
                VoiceMaskUi.drawAvatar(guiGraphics, 0, 0, 8, 8);
            }
            guiGraphics.pose().popPose();
        }

        if (hovered) {
            List<FormattedCharSequence> tooltip = new ArrayList<>();
            if (this.group.getGroup().getType().equals(de.maxhenkel.voicechat.api.Group.Type.NORMAL)) {
                tooltip.add(Component.translatable("message.voicechat.group_title", Component.literal(this.group.getGroup().getName())).getVisualOrderText());
            } else {
                tooltip.add(Component.translatable(
                        "message.voicechat.group_type_title",
                        Component.literal(this.group.getGroup().getName()),
                        GroupType.fromType(this.group.getGroup().getType()).getTranslation()
                ).getVisualOrderText());
            }

            if (members.isEmpty()) {
                tooltip.add(NO_GROUP_MEMBERS.getVisualOrderText());
            } else {
                tooltip.add(GROUP_MEMBERS.getVisualOrderText());
                int maxMembers = 10;
                for (int i = 0; i < members.size(); i++) {
                    if (i >= maxMembers) {
                        tooltip.add(Component.translatable("message.voicechat.more_members", members.size() - maxMembers).withStyle(ChatFormatting.GRAY).getVisualOrderText());
                        break;
                    }
                    PlayerState state = members.get(i);
                    Component memberLabel = VoiceChatCompat.isOwnUuid(state.getUuid())
                            ? Component.literal(state.getName())
                            : RecentVoices.labelOf(state.getUuid());
                    tooltip.add(Component.literal("  ").append(memberLabel).withStyle(ChatFormatting.GRAY).getVisualOrderText());
                }
            }

            this.parent.postRender(() -> guiGraphics.renderTooltip(this.minecraft.font, tooltip, mouseX, mouseY));
        }

        ci.cancel();
    }
}
