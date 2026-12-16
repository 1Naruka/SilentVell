package com.silentveil.compat.voicechat;

import de.maxhenkel.voicechat.voice.common.PlayerState;

import javax.annotation.Nullable;

public interface VolumeEntryState {
    @Nullable
    PlayerState silentveil$getPlayerState();
}
