package com.silentveil.mixin;

import com.silentveil.SilentVeilConfig;
import com.silentveil.client.OpBypass;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.controls.KeyBindsList;
import org.apache.commons.lang3.ArrayUtils;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.ArrayList;
import java.util.List;

@Mixin(KeyBindsList.class)
public abstract class KeyBindsListMixin {

    @Redirect(
            method = "<init>",
            at = @At(
                    value = "INVOKE",
                    target = "Lorg/apache/commons/lang3/ArrayUtils;clone([Ljava/lang/Object;)[Ljava/lang/Object;",
                    remap = false
            )
    )
    private Object[] silentveil$hideBlockedKeyMappings(Object[] original) {
        Object[] cloned = ArrayUtils.clone(original);
        if (OpBypass.isActive() || !(cloned instanceof KeyMapping[] keyMappings)) {
            return cloned;
        }

        Minecraft mc = Minecraft.getInstance();
        SilentVeilConfig.Values cfg = SilentVeilConfig.active();
        if (!cfg.blockTabList() && !cfg.blockSocialAndReporting()) {
            return cloned;
        }

        KeyMapping playerListKey = mc.options.keyPlayerList;
        KeyMapping socialKey = mc.options.keySocialInteractions;
        List<KeyMapping> filtered = new ArrayList<>(keyMappings.length);
        for (KeyMapping mapping : keyMappings) {
            if ((cfg.blockTabList() && mapping == playerListKey)
                    || (cfg.blockSocialAndReporting() && mapping == socialKey)) {
                continue;
            }
            filtered.add(mapping);
        }
        return filtered.toArray(new KeyMapping[0]);
    }
}
