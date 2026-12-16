package com.silentveil.mixin.voicechat;

import com.silentveil.SilentVeilConfig;
import com.silentveil.client.OpBypass;
import com.silentveil.client.VoiceMaskUi;
import com.silentveil.compat.voicechat.AnonymousVolumeScreen;
import com.silentveil.compat.voicechat.VoiceChatCompat;
import de.maxhenkel.voicechat.gui.VoiceChatScreenBase;
import de.maxhenkel.voicechat.gui.volume.AdjustVolumeList;
import de.maxhenkel.voicechat.gui.volume.AdjustVolumesScreen;
import de.maxhenkel.voicechat.gui.widgets.ListScreenBase;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import javax.annotation.Nullable;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

@Mixin(value = AdjustVolumesScreen.class, remap = false)
public abstract class VoiceChatAdjustVolumesScreenMixin extends ListScreenBase implements AnonymousVolumeScreen {

    @Unique
    private static final int SV_HEADER_SIZE = 16;
    @Unique
    private static final int SV_FOOTER_SIZE = 8;
    @Unique
    private static final int SV_UNIT_SIZE = 18;
    @Unique
    private static final Component SV_NO_RECENT_VOICES =
            Component.translatable("silentveil.voice.empty").withStyle(ChatFormatting.GRAY);

    @Shadow
    @Final
    protected static ResourceLocation TEXTURE;

    @Shadow
    @Final
    protected static Component TITLE;

    @Shadow
    protected AdjustVolumeList volumeList;

    @Shadow
    protected EditBox searchBox;

    @Shadow
    protected String lastSearch;

    @Shadow
    protected int units;

    @Unique
    @Nullable
    private UUID silentveil$aimedPlayerUuid;

    @Unique
    private boolean silentveil$aimedCaptured;

    @Unique
    private boolean silentveil$lastAnonymousMode;

    @Unique
    private boolean silentveil$searchBoxLocked;

    @Unique
    private long silentveil$lastRefreshMs;

    @Unique
    private List<UUID> silentveil$lastRenderedUuids = Collections.emptyList();

    protected VoiceChatAdjustVolumesScreenMixin(Component title, int xSize, int ySize) {
        super(title, xSize, ySize);
    }

    @Override
    @Nullable
    public UUID silentveil$getAimedPlayerUuid() {
        return this.silentveil$aimedPlayerUuid;
    }

    @Override
    public void silentveil$setLastRenderedUuids(List<UUID> uuids) {
        this.silentveil$lastRenderedUuids = uuids != null ? uuids : Collections.emptyList();
    }

    @Unique
    private static boolean silentveil$isAnonymousMode() {
        return SilentVeilConfig.active().svcAnonymousVolumes() && !OpBypass.isActive();
    }

    @Unique
    private void silentveil$syncSearchBoxLockState(boolean anonymous) {
        if (this.searchBox == null) {
            return;
        }
        if (anonymous) {
            this.silentveil$searchBoxLocked = true;
            this.lastSearch = "";
            if (!this.searchBox.getValue().isEmpty()) {
                this.searchBox.setValue("");
            }
            this.searchBox.setEditable(false);
            this.searchBox.setVisible(false);
            this.searchBox.active = false;
            this.searchBox.setFocused(false);
            if (this.getFocused() == this.searchBox) {
                this.setFocused(null);
            }
        } else if (this.silentveil$searchBoxLocked) {
            this.silentveil$searchBoxLocked = false;
            this.searchBox.setVisible(true);
            this.searchBox.setEditable(true);
            this.searchBox.active = true;
        }
    }

    @Inject(method = "init", at = @At("HEAD"), remap = true)
    private void silentveil$captureAimedPlayerOnOpen(CallbackInfo ci) {
        if (!this.silentveil$aimedCaptured && SilentVeilConfig.active().svcAnonymousVolumes()) {
            this.silentveil$aimedCaptured = true;
            this.silentveil$aimedPlayerUuid = VoiceMaskUi.findAimedPlayer(
                    SilentVeilConfig.active().svcLookDistance()
            );
        }
    }

    @Inject(method = "init", at = @At("TAIL"), remap = true)
    private void silentveil$configureSearchBoxOnInit(CallbackInfo ci) {
        this.silentveil$searchBoxLocked = false;
        boolean anonymous = silentveil$isAnonymousMode();
        this.silentveil$lastAnonymousMode = anonymous;
        this.silentveil$syncSearchBoxLockState(anonymous);
    }

    @Inject(method = "tick", at = @At("HEAD"), remap = true)
    private void silentveil$syncStateAndRefreshOnTick(CallbackInfo ci) {
        boolean anonymous = silentveil$isAnonymousMode();
        if (anonymous != this.silentveil$lastAnonymousMode) {
            this.silentveil$lastAnonymousMode = anonymous;
            this.silentveil$syncSearchBoxLockState(anonymous);
            if (this.volumeList != null) {
                if (anonymous) {
                    this.volumeList.setFilter("");
                }
                this.volumeList.updateEntryList();
            }
            return;
        }

        if (anonymous) {
            this.silentveil$syncSearchBoxLockState(true);
            long now = System.currentTimeMillis();
            if (this.volumeList != null
                    && now - this.silentveil$lastRefreshMs >= 250L
                    && this.minecraft != null
                    && !this.minecraft.mouseHandler.isLeftPressed()
                    && VoiceChatCompat.isShowingPlayersTab(this.volumeList)) {
                this.silentveil$lastRefreshMs = now;
                List<UUID> currentUuids = VoiceChatCompat.collectEligibleOrderedUuids(this.silentveil$aimedPlayerUuid);
                if (!currentUuids.equals(this.silentveil$lastRenderedUuids)) {
                    this.volumeList.updateEntryList();
                }
            }
        }
    }

    @Inject(method = "checkSearchStringUpdate", at = @At("HEAD"), cancellable = true, remap = false)
    private void silentveil$blockSearchFilterWhenLocked(String string, CallbackInfo ci) {
        if (silentveil$isAnonymousMode()) {
            this.lastSearch = "";
            if (this.searchBox != null && !this.searchBox.getValue().isEmpty()) {
                this.searchBox.setValue("");
            }
            ci.cancel();
        }
    }

    @Inject(method = "mouseClicked", at = @At("HEAD"), remap = true)
    private void silentveil$preventSearchFocusOnClick(double mouseX, double mouseY, int button, CallbackInfoReturnable<Boolean> cir) {
        if (silentveil$isAnonymousMode()) {
            this.silentveil$syncSearchBoxLockState(true);
        }
    }

    @Inject(method = "renderBackground", at = @At("HEAD"), cancellable = true, remap = false)
    private void silentveil$renderBackgroundWithoutSearchIcon(
            GuiGraphics guiGraphics,
            int mouseX,
            int mouseY,
            float delta,
            CallbackInfo ci
    ) {
        if (!silentveil$isAnonymousMode()) {
            return;
        }
        guiGraphics.blit(TEXTURE, this.guiLeft, this.guiTop, 0, 0, this.xSize, SV_HEADER_SIZE);
        for (int i = 0; i < this.units; i++) {
            guiGraphics.blit(TEXTURE, this.guiLeft, this.guiTop + SV_HEADER_SIZE + SV_UNIT_SIZE * i, 0, SV_HEADER_SIZE, this.xSize, SV_UNIT_SIZE);
        }
        guiGraphics.blit(TEXTURE, this.guiLeft, this.guiTop + SV_HEADER_SIZE + SV_UNIT_SIZE * this.units, 0, SV_HEADER_SIZE + SV_UNIT_SIZE, this.xSize, SV_FOOTER_SIZE);
        ci.cancel();
    }

    @Inject(method = "renderForeground", at = @At("HEAD"), cancellable = true, remap = false)
    private void silentveil$renderForegroundWithoutSearchBox(
            GuiGraphics guiGraphics,
            int mouseX,
            int mouseY,
            float delta,
            CallbackInfo ci
    ) {
        if (!silentveil$isAnonymousMode()) {
            return;
        }
        this.silentveil$syncSearchBoxLockState(true);

        SilentVeilConfig.Values cfg = SilentVeilConfig.active();
        guiGraphics.drawString(this.font, TITLE, this.width / 2 - this.font.width(TITLE) / 2, this.guiTop + 5, VoiceChatScreenBase.FONT_COLOR, false);
        if (cfg.svcRecentVoiceSeconds() > 0 || cfg.svcLookDistance() > 0) {
            Component header = cfg.svcRecentVoiceSeconds() > 0
                    ? Component.translatable("silentveil.voice.header", cfg.svcRecentVoiceSeconds()).withStyle(ChatFormatting.GRAY)
                    : Component.translatable("silentveil.voice.ahead").withStyle(ChatFormatting.GRAY);
            guiGraphics.drawCenteredString(this.font, header, this.width / 2, this.guiTop + SV_HEADER_SIZE + 5, 0xFFAAAAAA);
        }

        if (this.volumeList != null && !this.volumeList.isEmpty()) {
            this.volumeList.render(guiGraphics, mouseX, mouseY, delta);
        } else {
            guiGraphics.drawCenteredString(
                    this.font,
                    SV_NO_RECENT_VOICES,
                    this.width / 2,
                    this.guiTop + SV_HEADER_SIZE + (this.units * SV_UNIT_SIZE) / 2 - this.font.lineHeight / 2,
                    0xFFAAAAAA
            );
        }
        ci.cancel();
    }
}
