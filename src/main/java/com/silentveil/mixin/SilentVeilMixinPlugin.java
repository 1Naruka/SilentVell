package com.silentveil.mixin;

import net.minecraftforge.fml.loading.FMLLoader;
import net.minecraftforge.fml.loading.LoadingModList;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.List;
import java.util.Set;

public final class SilentVeilMixinPlugin implements IMixinConfigPlugin {
    private static final String JADE_MIXIN_PREFIX = "com.silentveil.mixin.jade.";
    private static final String JADE_ADDONS_MIXIN_PREFIX = "com.silentveil.mixin.jadeaddons.";
    private static final String VOICECHAT_MIXIN_PREFIX = "com.silentveil.mixin.voicechat.";

    private boolean jadeLoaded;
    private boolean jadeAddonsLoaded;
    private boolean voicechatLoaded;

    @Override
    public void onLoad(String mixinPackage) {
        this.jadeLoaded = isModLoaded("jade");
        this.jadeAddonsLoaded = this.jadeLoaded && isModLoaded("jadeaddons");
        this.voicechatLoaded = isModLoaded("voicechat");
    }

    private static boolean isModLoaded(String modId) {
        LoadingModList modList = FMLLoader.getLoadingModList();
        return modList != null && modList.getModFileById(modId) != null;
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        if (mixinClassName.startsWith(JADE_MIXIN_PREFIX)) {
            return this.jadeLoaded;
        }
        if (mixinClassName.startsWith(JADE_ADDONS_MIXIN_PREFIX)) {
            return this.jadeAddonsLoaded;
        }
        if (mixinClassName.startsWith(VOICECHAT_MIXIN_PREFIX)) {
            return this.voicechatLoaded;
        }
        return true;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
    }

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }
}
