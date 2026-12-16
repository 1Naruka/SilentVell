package com.silentveil.mixin.voicechat;

import com.silentveil.SilentVeilConfig;
import com.silentveil.client.OpBypass;
import com.silentveil.compat.voicechat.VoiceChatCompat;
import de.maxhenkel.voicechat.gui.group.GroupEntry;
import de.maxhenkel.voicechat.gui.group.GroupList;
import de.maxhenkel.voicechat.gui.widgets.ListScreenListBase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = GroupList.class, remap = false)
public abstract class VoiceChatGroupListMixin extends ListScreenListBase<GroupEntry> {

    protected VoiceChatGroupListMixin(int width, int height, int top, int size) {
        super(width, height, top, size);
    }

    @Inject(method = "updateMembers", at = @At("TAIL"), remap = false)
    private void silentveil$sortGroupMembersAnonymously(CallbackInfo ci) {
        if (SilentVeilConfig.active().svcHideGroupHud() && !OpBypass.isActive()) {
            this.children().sort((a, b) -> VoiceChatCompat.compareGroupMembers(
                    a.getState().getUuid(),
                    b.getState().getUuid()
            ));
        }
    }
}
