package com.silentveil.mixin.voicechat;

import com.silentveil.SilentVeilConfig;
import com.silentveil.client.OpBypass;
import de.maxhenkel.voicechat.configbuilder.entry.AbstractConfigEntry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = AbstractConfigEntry.class, remap = false)
public abstract class VoiceChatConfigEntryMixin<T> {

    @Shadow
    protected String key;

    @SuppressWarnings("unchecked")
    @Inject(method = "get", at = @At("HEAD"), cancellable = true, remap = false)
    private void silentveil$forceShowGroupHudDisabled(CallbackInfoReturnable<T> cir) {
        if ("show_group_hud".equals(this.key) && SilentVeilConfig.active().svcHideGroupHud() && !OpBypass.isActive()) {
            cir.setReturnValue((T) Boolean.FALSE);
        }
    }

    @SuppressWarnings("unchecked")
    @Inject(
            method = "set(Ljava/lang/Object;)Lde/maxhenkel/voicechat/configbuilder/entry/AbstractConfigEntry;",
            at = @At("HEAD"),
            cancellable = true,
            remap = false
    )
    private void silentveil$blockShowGroupHudModification(
            T newValue,
            CallbackInfoReturnable<AbstractConfigEntry<T>> cir
    ) {
        if ("show_group_hud".equals(this.key) && SilentVeilConfig.active().svcHideGroupHud() && !OpBypass.isActive()) {
            cir.setReturnValue((AbstractConfigEntry<T>) (Object) this);
        }
    }
}
