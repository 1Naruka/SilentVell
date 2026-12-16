package com.silentveil.mixin.voicechat;

import com.silentveil.SilentVeilConfig;
import com.silentveil.client.OpBypass;
import com.silentveil.compat.voicechat.VoiceChatCompat;
import de.maxhenkel.voicechat.gui.group.JoinGroupEntry;
import de.maxhenkel.voicechat.gui.group.JoinGroupList;
import de.maxhenkel.voicechat.gui.widgets.ListScreenListBase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = JoinGroupList.class, remap = false)
public abstract class VoiceChatJoinGroupListMixin extends ListScreenListBase<JoinGroupEntry> {

    protected VoiceChatJoinGroupListMixin(int width, int height, int top, int size) {
        super(width, height, top, size);
    }

    @Inject(method = "updateGroups", at = @At("TAIL"), remap = false)
    private void silentveil$sortJoinGroupMembersAnonymously(CallbackInfo ci) {
        if (SilentVeilConfig.active().svcHideGroupHud() && !OpBypass.isActive()) {
            for (JoinGroupEntry entry : this.children()) {
                entry.getGroup().getMembers().sort((a, b) -> VoiceChatCompat.compareGroupMembers(
                        a.getUuid(),
                        b.getUuid()
                ));
            }
        }
    }
}
