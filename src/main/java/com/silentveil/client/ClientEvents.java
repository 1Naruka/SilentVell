package com.silentveil.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.silentveil.SilentVeil;
import com.silentveil.SilentVeilConfig;
import com.silentveil.compat.voicechat.VoiceChatCompat;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ChatOptionsScreen;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.InBedChatScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.reporting.ChatReportScreen;
import net.minecraft.client.gui.screens.reporting.ChatSelectionScreen;
import net.minecraft.client.gui.screens.reporting.ReportReasonSelectionScreen;
import net.minecraft.client.gui.screens.social.SocialInteractionsScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PlayerHeadItem;
import net.minecraft.world.item.WrittenBookItem;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.event.RenderNameTagEvent;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Locale;

@Mod.EventBusSubscriber(modid = SilentVeil.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class ClientEvents {
    private static boolean altWHeld;

    private ClientEvents() {
    }

    public static void applySyncedConfig(SilentVeilConfig.Values values) {
        SilentVeilConfig.applySynced(values);
        applyActiveConfigOnClientThread();
    }

    public static void onLocalConfigChanged() {
        Minecraft mc = Minecraft.getInstance();
        if (mc != null) {
            mc.execute(ClientEvents::applyActiveConfigOnClientThread);
        }
    }

    public static void onBypassRevoked() {
        Minecraft mc = Minecraft.getInstance();
        if (isBlockedScreen(mc.screen)) {
            mc.setScreen(null);
        }
        refreshVoiceChatScreens();
    }

    private static void applyActiveConfigOnClientThread() {
        OpBypass.onConfigChanged();
        Minecraft mc = Minecraft.getInstance();
        if (isBlockedScreen(mc.screen)) {
            mc.setScreen(null);
        }
        refreshVoiceChatScreens();
    }

    private static void refreshVoiceChatScreens() {
        if (ModList.get().isLoaded("voicechat")) {
            VoiceChatCompat.refreshOpenScreens();
        }
    }

    @SubscribeEvent
    public static void onKeyInput(InputEvent.Key event) {
        int key = event.getKey();
        int action = event.getAction();

        if (action == GLFW.GLFW_RELEASE
                && (key == GLFW.GLFW_KEY_W || key == GLFW.GLFW_KEY_LEFT_ALT || key == GLFW.GLFW_KEY_RIGHT_ALT)) {
            altWHeld = false;
            return;
        }

        if (key != GLFW.GLFW_KEY_W || action != GLFW.GLFW_PRESS) {
            return;
        }

        int modifiers = event.getModifiers();
        boolean altDown = (modifiers & GLFW.GLFW_MOD_ALT) != 0;
        // Ignore Ctrl+Alt (AltGr on ABNT2/European layouts).
        boolean ctrlDown = (modifiers & GLFW.GLFW_MOD_CONTROL) != 0;

        if (!altDown || ctrlDown || altWHeld) {
            return;
        }

        altWHeld = true;

        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (!OpBypass.canToggle(player)) {
            return;
        }

        Screen currentScreen = mc.screen;
        if (currentScreen != null
                && !(currentScreen instanceof InBedChatScreen)
                && !(currentScreen instanceof ChatOptionsScreen)
                && !isVoiceChatScreen(currentScreen)) {
            return;
        }

        boolean unlocked = OpBypass.toggle(player);
        if (unlocked) {
            player.displayClientMessage(
                    Component.translatable("silentveil.bypass.on").withStyle(ChatFormatting.GREEN),
                    true
            );
        } else {
            player.displayClientMessage(
                    Component.translatable("silentveil.bypass.off").withStyle(ChatFormatting.RED),
                    true
            );
            if (isBlockedScreen(mc.screen)) {
                mc.setScreen(null);
            }
        }

        refreshVoiceChatScreens();
    }

    @SubscribeEvent
    public static void onClientLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        SilentVeilConfig.clearSynced();
        OpBypass.reset();
        RecentVoices.clear();
        altWHeld = false;
    }

    @SubscribeEvent
    public static void onClientLoggingIn(ClientPlayerNetworkEvent.LoggingIn event) {
        OpBypass.reset();
        RecentVoices.clear();
        altWHeld = false;
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }

        Minecraft mc = Minecraft.getInstance();
        if (altWHeld && !InputConstants.isKeyDown(mc.getWindow().getWindow(), GLFW.GLFW_KEY_W)) {
            altWHeld = false;
        }

        if (!OpBypass.isActive()) {
            if (isBlockedScreen(mc.screen)) {
                mc.setScreen(null);
            }
            if (SilentVeilConfig.active().blockTabList()) {
                mc.gui.getTabList().setVisible(false);
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onScreenOpening(ScreenEvent.Opening event) {
        if (isBlockedScreen(event.getNewScreen())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onRenderGuiOverlayPre(RenderGuiOverlayEvent.Pre event) {
        if (OpBypass.isActive()) {
            return;
        }

        SilentVeilConfig.Values cfg = SilentVeilConfig.active();
        ResourceLocation overlayId = event.getOverlay().id();
        if (cfg.blockTabList() && VanillaGuiOverlay.PLAYER_LIST.id().equals(overlayId)) {
            Minecraft.getInstance().gui.getTabList().setVisible(false);
            event.setCanceled(true);
            return;
        }

        if (cfg.hideScoreboards() && VanillaGuiOverlay.SCOREBOARD.id().equals(overlayId)) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onItemTooltip(ItemTooltipEvent event) {
        if (OpBypass.isActive()) {
            return;
        }

        ItemStack stack = event.getItemStack();
        List<Component> tooltip = event.getToolTip();
        if (stack.isEmpty() || tooltip.isEmpty()) {
            return;
        }

        SilentVeilConfig.Values cfg = SilentVeilConfig.active();
        if (cfg.maskSignedBooks() && stack.getItem() instanceof WrittenBookItem) {
            for (int i = 0; i < tooltip.size(); i++) {
                if (tooltip.get(i).getContents() instanceof TranslatableContents translatable
                        && "book.byAuthor".equals(translatable.getKey())) {
                    tooltip.set(
                            i,
                            Component.translatable("book.byAuthor", Component.translatable("silentveil.book.unknown_author"))
                                    .withStyle(ChatFormatting.GRAY)
                    );
                }
            }
            return;
        }

        if (cfg.maskPlayerHeads() && stack.getItem() instanceof PlayerHeadItem) {
            Component first = tooltip.get(0);
            if (first.getContents() instanceof TranslatableContents translatable
                    && translatable.getKey().endsWith(".named")) {
                tooltip.set(0, Component.translatable(stack.getItem().getDescriptionId()).withStyle(first.getStyle()));
            }

            String ownerName = extractSkullOwnerName(stack);
            if (ownerName != null && !ownerName.isEmpty()) {
                String lowerOwner = ownerName.toLowerCase(Locale.ROOT);
                for (int i = tooltip.size() - 1; i >= 1; i--) {
                    if (tooltip.get(i).getString().toLowerCase(Locale.ROOT).contains(lowerOwner)) {
                        tooltip.remove(i);
                    }
                }
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onRenderNameTag(RenderNameTagEvent event) {
        if (SilentVeilConfig.active().hideNametags() && event.getEntity() instanceof Player) {
            event.setResult(Event.Result.DENY);
        }
    }

    public static boolean isBlockedScreen(@Nullable Screen screen) {
        if (screen == null || OpBypass.isActive()) {
            return false;
        }
        SilentVeilConfig.Values cfg = SilentVeilConfig.active();
        if (cfg.lockChat() && screen instanceof ChatScreen && !(screen instanceof InBedChatScreen)) {
            return true;
        }
        if (cfg.blockSocialAndReporting()) {
            if (screen instanceof SocialInteractionsScreen
                    || screen instanceof ChatReportScreen
                    || screen instanceof ChatSelectionScreen
                    || screen instanceof ReportReasonSelectionScreen) {
                return true;
            }
            String className = screen.getClass().getName();
            return className.startsWith("net.minecraft.client.gui.screens.social.")
                    || className.startsWith("net.minecraft.client.gui.screens.reporting.");
        }
        return false;
    }

    @Nullable
    private static String extractSkullOwnerName(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        if (tag == null) {
            return null;
        }
        if (tag.contains(PlayerHeadItem.TAG_SKULL_OWNER, Tag.TAG_STRING)) {
            return tag.getString(PlayerHeadItem.TAG_SKULL_OWNER);
        }
        if (tag.contains(PlayerHeadItem.TAG_SKULL_OWNER, Tag.TAG_COMPOUND)) {
            CompoundTag ownerTag = tag.getCompound(PlayerHeadItem.TAG_SKULL_OWNER);
            if (ownerTag.contains("Name", Tag.TAG_STRING)) {
                return ownerTag.getString("Name");
            }
        }
        return null;
    }

    private static boolean isVoiceChatScreen(Screen screen) {
        return screen.getClass().getName().startsWith("de.maxhenkel.voicechat.gui.");
    }
}
