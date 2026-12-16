package com.silentveil.mixin.voicechat;

import com.silentveil.SilentVeilConfig;
import com.silentveil.client.OpBypass;
import com.silentveil.compat.voicechat.AnonymousVolumeScreen;
import com.silentveil.compat.voicechat.VoiceChatCompat;
import com.silentveil.compat.voicechat.VolumeEntryState;
import de.maxhenkel.voicechat.gui.volume.AdjustVolumeList;
import de.maxhenkel.voicechat.gui.volume.AdjustVolumesScreen;
import de.maxhenkel.voicechat.gui.volume.PlayerVolumeEntry;
import de.maxhenkel.voicechat.gui.volume.VolumeEntry;
import de.maxhenkel.voicechat.gui.widgets.ListScreenListBase;
import de.maxhenkel.voicechat.voice.common.PlayerState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Mixin(value = AdjustVolumeList.class, remap = false)
public abstract class VoiceChatAdjustVolumeListMixin extends ListScreenListBase<VolumeEntry> {

    @Shadow
    protected AdjustVolumesScreen screen;

    @Shadow
    protected String filter;

    protected VoiceChatAdjustVolumeListMixin(int width, int height, int top, int size) {
        super(width, height, top, size);
    }

    @Inject(method = "setFilter", at = @At("HEAD"), cancellable = true, remap = false)
    private void silentveil$ignoreSearchFilterWhenLocked(String newFilter, CallbackInfo ci) {
        if (SilentVeilConfig.active().svcAnonymousVolumes() && !OpBypass.isActive()) {
            this.filter = "";
            ci.cancel();
        }
    }

    @Inject(method = "updateEntryList", at = @At("TAIL"), remap = false)
    private void silentveil$filterToAimedAndRecentSpeakers(CallbackInfo ci) {
        if (!SilentVeilConfig.active().svcAnonymousVolumes() || OpBypass.isActive()) {
            return;
        }
        if (!VoiceChatCompat.isShowingPlayersTab((AdjustVolumeList) (Object) this)) {
            return;
        }

        List<VolumeEntry> nonPlayerEntries = new ArrayList<>();
        Map<UUID, PlayerState> existingStates = new HashMap<>();

        for (VolumeEntry entry : this.children()) {
            if (entry instanceof PlayerVolumeEntry) {
                PlayerState state = ((VolumeEntryState) entry).silentveil$getPlayerState();
                if (state == null) {
                    // SVC 2.6 represents the "Other" volume row as a PlayerVolumeEntry with null state.
                    nonPlayerEntries.add(entry);
                } else {
                    existingStates.put(state.getUuid(), state);
                }
            } else {
                nonPlayerEntries.add(entry);
            }
        }

        AnonymousVolumeScreen screenAccess = (AnonymousVolumeScreen) this.screen;
        UUID aimedUuid = screenAccess.silentveil$getAimedPlayerUuid();
        List<PlayerState> eligibleStates = VoiceChatCompat.collectEligiblePlayerStates(aimedUuid, existingStates);

        List<VolumeEntry> filteredEntries = new ArrayList<>(eligibleStates.size() + nonPlayerEntries.size());
        List<UUID> renderedUuids = new ArrayList<>(eligibleStates.size());
        for (PlayerState state : eligibleStates) {
            filteredEntries.add(new PlayerVolumeEntry(state, this.screen));
            renderedUuids.add(state.getUuid());
        }
        filteredEntries.addAll(nonPlayerEntries);

        screenAccess.silentveil$setLastRenderedUuids(renderedUuids);
        this.replaceEntries(filteredEntries);
        this.setScrollAmount(this.getScrollAmount());
    }
}
