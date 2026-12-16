package com.silentveil.compat.voicechat;

import javax.annotation.Nullable;
import java.util.List;
import java.util.UUID;

public interface AnonymousVolumeScreen {
    @Nullable
    UUID silentveil$getAimedPlayerUuid();

    void silentveil$setLastRenderedUuids(List<UUID> uuids);
}
