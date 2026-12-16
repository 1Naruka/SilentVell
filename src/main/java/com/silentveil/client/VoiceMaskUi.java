package com.silentveil.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.silentveil.SilentVeil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.UUID;

public final class VoiceMaskUi {
    private static final ResourceLocation AVATAR_TEXTURE =
            new ResourceLocation(SilentVeil.MOD_ID, "textures/gui/anonymous_avatar.png");
    private static final int TALKING_BORDER_COLOR = 0xFF55FF55;

    private VoiceMaskUi() {
    }

    @Nullable
    public static UUID findAimedPlayer(double maxDistance) {
        if (maxDistance <= 0.0D) {
            return null;
        }
        Minecraft mc = Minecraft.getInstance();
        Entity camera = mc.getCameraEntity();
        Level level = mc.level;
        if (camera == null || level == null) {
            return null;
        }

        Vec3 eyePos = camera.getEyePosition(1.0F);
        Vec3 lookVec = camera.getViewVector(1.0F);
        Vec3 maxEnd = eyePos.add(lookVec.scale(maxDistance));

        BlockHitResult blockHit = level.clip(new ClipContext(
                eyePos,
                maxEnd,
                ClipContext.Block.VISUAL,
                ClipContext.Fluid.NONE,
                camera
        ));
        Vec3 traceEnd = blockHit.getType() != HitResult.Type.MISS ? blockHit.getLocation() : maxEnd;
        AABB searchBox = camera.getBoundingBox().expandTowards(lookVec.scale(maxDistance)).inflate(1.0D);

        EntityHitResult entityHit = ProjectileUtil.getEntityHitResult(
                level,
                camera,
                eyePos,
                traceEnd,
                searchBox,
                candidate -> candidate instanceof Player
                        && candidate != camera
                        && candidate.isAlive()
                        && !candidate.isSpectator()
                        && (!candidate.isInvisible()
                                || (camera instanceof Player viewer && !candidate.isInvisibleTo(viewer))),
                0.3F
        );
        return entityHit != null ? entityHit.getEntity().getUUID() : null;
    }

    public static void drawAvatar(GuiGraphics guiGraphics, int x, int y, int width, int height) {
        RenderSystem.enableBlend();
        guiGraphics.blit(AVATAR_TEXTURE, x, y, width, height, 0.0F, 0.0F, 16, 16, 16, 16);
        RenderSystem.disableBlend();
    }

    public static void drawAvatar(GuiGraphics guiGraphics, int x, int y, int size, boolean talking) {
        drawAvatar(guiGraphics, x, y, size, size);
        if (talking) {
            guiGraphics.renderOutline(x, y, size, size, TALKING_BORDER_COLOR);
        }
    }
}
