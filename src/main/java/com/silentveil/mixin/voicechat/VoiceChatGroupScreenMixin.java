package com.silentveil.mixin.voicechat;

import com.silentveil.SilentVeilConfig;
import com.silentveil.client.OpBypass;
import de.maxhenkel.voicechat.gui.group.GroupScreen;
import de.maxhenkel.voicechat.gui.widgets.ToggleImageButton;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = GroupScreen.class, remap = false)
public abstract class VoiceChatGroupScreenMixin {

    @Shadow
    protected ToggleImageButton showHUD;

    @Unique
    private boolean silentveil$hudHidden;

    @Unique
    private void silentveil$syncShowHudButton() {
        if (this.showHUD == null) {
            return;
        }
        if (SilentVeilConfig.active().svcHideGroupHud() && !OpBypass.isActive()) {
            this.showHUD.visible = false;
            this.showHUD.active = false;
            this.silentveil$hudHidden = true;
        } else if (this.silentveil$hudHidden) {
            this.showHUD.visible = true;
            this.showHUD.active = true;
            this.silentveil$hudHidden = false;
        }
    }

    @Inject(method = "init", at = @At("TAIL"), remap = true)
    private void silentveil$hideGroupHudToggleOnInit(CallbackInfo ci) {
        this.silentveil$hudHidden = false;
        this.silentveil$syncShowHudButton();
    }

    @Inject(method = "checkButtons", at = @At("TAIL"), remap = false)
    private void silentveil$hideGroupHudToggleOnCheck(CallbackInfo ci) {
        this.silentveil$syncShowHudButton();
    }
}
