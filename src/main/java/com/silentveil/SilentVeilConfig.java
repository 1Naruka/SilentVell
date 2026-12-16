package com.silentveil;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.common.ForgeConfigSpec;

public final class SilentVeilConfig {
    public static final ForgeConfigSpec SPEC;

    private static final ForgeConfigSpec.BooleanValue ALLOW_OP_BYPASS;
    private static final ForgeConfigSpec.IntValue OP_PERMISSION_LEVEL;

    private static final ForgeConfigSpec.BooleanValue HIDE_NAMETAGS;
    private static final ForgeConfigSpec.BooleanValue LOCK_CHAT;
    private static final ForgeConfigSpec.BooleanValue BLOCK_TAB_LIST;
    private static final ForgeConfigSpec.BooleanValue BLOCK_SOCIAL_AND_REPORTING;
    private static final ForgeConfigSpec.BooleanValue HIDE_SCOREBOARDS;

    private static final ForgeConfigSpec.BooleanValue MASK_SIGNED_BOOKS;
    private static final ForgeConfigSpec.BooleanValue MASK_PLAYER_HEADS;

    private static final ForgeConfigSpec.BooleanValue JADE_BLOCK_PLAYERS;
    private static final ForgeConfigSpec.BooleanValue JADE_HIDE_PET_OWNERS;
    private static final ForgeConfigSpec.BooleanValue JADE_HIDE_BLOCK_OWNERS;

    private static final ForgeConfigSpec.BooleanValue SVC_ANONYMOUS_VOLUMES;
    private static final ForgeConfigSpec.IntValue SVC_LOOK_DISTANCE;
    private static final ForgeConfigSpec.IntValue SVC_RECENT_VOICE_SECONDS;
    private static final ForgeConfigSpec.BooleanValue SVC_HIDE_GROUP_HUD;
    private static final ForgeConfigSpec.BooleanValue SVC_BLOCK_DEBUG_OVERLAY;

    private static volatile Values local = Values.DEFAULTS;
    private static volatile Values synced;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();

        builder.push("general");
        ALLOW_OP_BYPASS = builder
                .comment("Lets operators toggle client restrictions with Alt+W.")
                .define("allowOpBypass", true);
        OP_PERMISSION_LEVEL = builder
                .comment("Minimum OP level needed for the Alt+W toggle.")
                .defineInRange("opPermissionLevel", 2, 0, 4);
        builder.pop();

        builder.push("vanilla");
        HIDE_NAMETAGS = builder
                .comment("Hides floating nametags above players.")
                .define("hideNametags", true);
        LOCK_CHAT = builder
                .comment("Locks the chat HUD, chat/command input, and chat visibility option. The Leave Bed button still works.")
                .define("lockChat", true);
        BLOCK_TAB_LIST = builder
                .comment("Disables the Tab player list and removes its binding from Controls.")
                .define("blockTabList", true);
        BLOCK_SOCIAL_AND_REPORTING = builder
                .comment("Blocks the Social Interactions screen, player reporting screens, and the pause menu report button.")
                .define("blockSocialAndReporting", true);
        HIDE_SCOREBOARDS = builder
                .comment("Hides sidebar and below-name scoreboards.")
                .define("hideScoreboards", true);
        builder.pop();

        builder.push("items");
        MASK_SIGNED_BOOKS = builder
                .comment("Replaces signed book authors in NBT and tooltips.")
                .define("maskSignedBooks", true);
        MASK_PLAYER_HEADS = builder
                .comment("Uses the default skin and generic name for player heads.")
                .define("maskPlayerHeads", true);
        builder.pop();

        builder.push("jade");
        JADE_BLOCK_PLAYERS = builder
                .comment("Stops Jade from targeting players or displaying player tooltips.")
                .define("jadeBlockPlayers", true);
        JADE_HIDE_PET_OWNERS = builder
                .comment("Hides tamed pet owners in Jade.")
                .define("jadeHidePetOwners", true);
        JADE_HIDE_BLOCK_OWNERS = builder
                .comment("Strips player owner lines from Jade Addons block tooltips and sync data.")
                .define("jadeHideBlockOwners", true);
        builder.pop();

        builder.push("voicechat");
        SVC_ANONYMOUS_VOLUMES = builder
                .comment("Shows only the aimed player and recent speakers in the Simple Voice Chat volume list, without real names or search.")
                .define("svcAnonymousVolumes", true);
        SVC_LOOK_DISTANCE = builder
                .comment("Raycast reach in blocks for matching the player in your crosshair (0 disables crosshair matching).")
                .defineInRange("svcLookDistance", 16, 0, 64);
        SVC_RECENT_VOICE_SECONDS = builder
                .comment("How many seconds a recent speaker stays in the anonymous volume list.")
                .defineInRange("svcRecentVoiceSeconds", 30, 0, 600);
        SVC_HIDE_GROUP_HUD = builder
                .comment("Hides the voice group HUD, masks group screens, and locks the group HUD toggle.")
                .define("svcHideGroupHud", true);
        SVC_BLOCK_DEBUG_OVERLAY = builder
                .comment("Disables the Simple Voice Chat debug overlay.")
                .define("svcBlockDebugOverlay", true);
        builder.pop();

        SPEC = builder.build();
    }

    private SilentVeilConfig() {
    }

    public static Values active() {
        Values serverValues = synced;
        return serverValues != null ? serverValues : local;
    }

    public static Values local() {
        return local;
    }

    public static void reloadLocal() {
        local = new Values(
                ALLOW_OP_BYPASS.get(),
                OP_PERMISSION_LEVEL.get(),
                HIDE_NAMETAGS.get(),
                LOCK_CHAT.get(),
                BLOCK_TAB_LIST.get(),
                BLOCK_SOCIAL_AND_REPORTING.get(),
                HIDE_SCOREBOARDS.get(),
                MASK_SIGNED_BOOKS.get(),
                MASK_PLAYER_HEADS.get(),
                JADE_BLOCK_PLAYERS.get(),
                JADE_HIDE_PET_OWNERS.get(),
                JADE_HIDE_BLOCK_OWNERS.get(),
                SVC_ANONYMOUS_VOLUMES.get(),
                SVC_LOOK_DISTANCE.get(),
                SVC_RECENT_VOICE_SECONDS.get(),
                SVC_HIDE_GROUP_HUD.get(),
                SVC_BLOCK_DEBUG_OVERLAY.get()
        );
    }

    public static void applySynced(Values serverValues) {
        synced = serverValues;
    }

    public static void clearSynced() {
        synced = null;
    }

    public record Values(
            boolean allowOpBypass,
            int opPermissionLevel,
            boolean hideNametags,
            boolean lockChat,
            boolean blockTabList,
            boolean blockSocialAndReporting,
            boolean hideScoreboards,
            boolean maskSignedBooks,
            boolean maskPlayerHeads,
            boolean jadeBlockPlayers,
            boolean jadeHidePetOwners,
            boolean jadeHideBlockOwners,
            boolean svcAnonymousVolumes,
            int svcLookDistance,
            int svcRecentVoiceSeconds,
            boolean svcHideGroupHud,
            boolean svcBlockDebugOverlay
    ) {
        public static final Values DEFAULTS = new Values(
                true, 2,
                true, true, true, true, true,
                true, true,
                true, true, true,
                true, 16, 30, true, true
        );

        public void encode(FriendlyByteBuf buf) {
            buf.writeBoolean(allowOpBypass);
            buf.writeVarInt(opPermissionLevel);
            buf.writeBoolean(hideNametags);
            buf.writeBoolean(lockChat);
            buf.writeBoolean(blockTabList);
            buf.writeBoolean(blockSocialAndReporting);
            buf.writeBoolean(hideScoreboards);
            buf.writeBoolean(maskSignedBooks);
            buf.writeBoolean(maskPlayerHeads);
            buf.writeBoolean(jadeBlockPlayers);
            buf.writeBoolean(jadeHidePetOwners);
            buf.writeBoolean(jadeHideBlockOwners);
            buf.writeBoolean(svcAnonymousVolumes);
            buf.writeVarInt(svcLookDistance);
            buf.writeVarInt(svcRecentVoiceSeconds);
            buf.writeBoolean(svcHideGroupHud);
            buf.writeBoolean(svcBlockDebugOverlay);
        }

        public static Values decode(FriendlyByteBuf buf) {
            return new Values(
                    buf.readBoolean(),
                    buf.readVarInt(),
                    buf.readBoolean(),
                    buf.readBoolean(),
                    buf.readBoolean(),
                    buf.readBoolean(),
                    buf.readBoolean(),
                    buf.readBoolean(),
                    buf.readBoolean(),
                    buf.readBoolean(),
                    buf.readBoolean(),
                    buf.readBoolean(),
                    buf.readBoolean(),
                    buf.readVarInt(),
                    buf.readVarInt(),
                    buf.readBoolean(),
                    buf.readBoolean()
            );
        }
    }
}
