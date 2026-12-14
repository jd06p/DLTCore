package com.jonathan.chatoverhaul;

import com.jonathan.chatoverhaul.client.ChatOverhaulConfig;
import com.jonathan.chatoverhaul.config.ChatOverhaulServerConfig;
import com.jonathan.chatoverhaul.config.ConfigMigration;
import com.jonathan.chatoverhaul.network.ChatOverhaulNetwork;
import com.jonathan.chatoverhaul.registry.DLTCoreSounds;
import com.jonathan.chatoverhaul.worldgen.HubSkyfireFeature;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;

/**
 * DLTCore (mod ID kept as "chatoverhaul" internally - see README)
 *
 * All the actual work happens elsewhere:
 *  - mixin/PlayerDisplayMessageMixin, mixin/PlayerListBroadcastMixin: chat
 *    message rewrites (The Arg Container / The Wonderland / vanilla join-leave).
 *  - event/FirstJoinSequence, event/TickScheduler: the scripted first-join
 *    chat sequence.
 *  - event/CrossMechanicHandler: the Wonderland cross compat mechanic.
 *  - event/RecipeUnlockHandler: unlocks every registered recipe (vanilla and
 *    mod-added) for a player on login, via the vanilla recipe-book API.
 *  - event/JumpgradeAbilityHandler: right-click the_arg_container:jumpgrade to
 *    trade 5 XP levels for 120s of no-particle Jump Boost III, a 120s item
 *    cooldown, and the level-up sound (server-side Forge event, item untouched).
 *  - event/ExchangerAbilityHandler: right-click the_arg_container:exchanger to
 *    trade 10 XP levels for 70s of no-particle Strength II and Resistance III,
 *    the_wonderland:thespawn_laugh, and a 70s item cooldown (server-side Forge
 *    event, item untouched); also replaces the item's shipped tooltip text via
 *    the Forge tooltip event (the shipped ARG item has no right-click mechanic).
 *  - event/DismantlerToggleHandler: chat code A7d5 toggles the held
 *    the_arg_container:dismantler between Inactive (passive fall-damage
 *    negation on while held) and Activated (infinite no-particle Haste III
 *    while held, fall negation off); player-only messages + orb-pickup sound,
 *    mode resets to Inactive on disconnect.
 *  - mixin/arg/FallOverwriteMixin: cancels The ARG Container's intrinsic
 *    per-tick fallDistance zeroing (FallOverwriteProcedure) only while the
 *    Dismantler is activated, so activated players take normal fall damage
 *    while the inactive Dismantler keeps its original negation.
 *  - event/DimensionKeepInventoryHandler: dimension-scoped keep inventory.
 *  - event/ElytraRestrictionHandler: Elytra shutoff near specific entities.
 *  - event/DimensionEntrySlowFallingHandler: safety Slow Falling on
 *    entering Broken Script/Arg Container dimensions.
 *  - mixin/cpapi/PortalPlacerMixin: blocks Custom Portal API portal
 *    ignition inside Wonderland/Broken Script/Arg Container dimensions.
 *  - mixin/rus/CodesProcedureMixin: disables The Broken Script's Null
 *    chat-response system.
 *  - event/WonderlandAdventureModeHandler: forces Adventure Mode inside
 *    four specific Wonderland dimensions, restores Survival on exit.
 *  - event/WonderlandDeathRespawnHandler: keeps a player in the same
 *    Wonderland dimension they died in, across respawn.
 *  - event/NotRealEventHandler: the "im not real" chat-triggered sequence.
 *  - event/NullJoinCommandInterceptor: definitive fix for "null joined the
 *    game" via CommandEvent, independent of the two mixin-based guesses.
 *  - mixin/arg/JukeboxRitualGateMixin, event/Entity303RitualManager,
 *    event/RitualState, event/RitualInstance: the Entity303 (evil_user_0)
 *    ritual/bossfight system, triggered by playing the user_0 music disc
 *    on a jukebox in the_arg_container:moonfalldimension. The "encounter"
 *    spans the whole thing (clone phase through the boss's actual
 *    lifetime) - see Entity303RitualManager's class doc for how that
 *    lifecycle works, including the Moonfall escape-prevention and
 *    block-placement restrictions that apply for its duration. Also
 *    includes a position/dimension failsafe against the boss getting
 *    stranded, a boosted FOLLOW_RANGE attribute for long-range chasing,
 *    a spawn-event (sound + lightning), and a one-time 50%-health second
 *    phase (lightning, Darkness, sounds, a rapid glitch title sequence,
 *    and red dialogue).
 *  - PlayerListBroadcastMixin also rewrites evil_user_0's "user0" chat
 *    speaker name to "Entity303" and Steven's "<Steven>" to "<BLANK>".
 *    evil_user_0's floating nametag rename to "Entity303" is handled via
 *    KubeJS (kubejs_reference/server_scripts/rename_evil_user_0.js),
 *    matching the established pattern already used for other entities.
 *  - event/IntegrityBossBarHandler: red vanilla-style boss bar tracking
 *    health for thebrokenscript:integrity_bossfight.
 *  - event/Day60Event, event/Day60Tracker: a world-level, one-shot scripted
 *    sequence that plays when the overworld's displayed day counter reaches
 *    in-game day 60 (reversed "<\u273A>" dialogue with a 10-second silence,
 *    /stopsound, minecraft:music.end, then Darkness + screenshake + the
 *    spawn scream + thebrokenscript:nullishereloop under a rapid 3-cycle
 *    glitch title sequence) - see Day60Event's class doc for the full
 *    timeline and the zero-indexed day-counting fix.
 *  - network/ChatOverhaulNetwork, network/ClientAlertPacket,
 *    client/FakeLwjglAlert: the client-bound channel that fires the fake
 *    "LWJGL Alert" ("I WILL BE BACK") when the Entity303 boss is actually
 *    killed. The alert itself is strictly client-side (native Windows
 *    MessageBox via JNA, reached through DistExecutor), so a dedicated
 *    server never loads or runs any of it.
 *  - mixin/instability/InstabilityItemMixin: stops the INSTABILITY music
 *    disc from firing its whole effect sequence (particles, rain/night,
 *    isDiscPlaying -> window glitch) from a plain right-click on any block.
 *    The mod runs its procedure regardless of whether RecordItem actually
 *    inserted the disc, so it is gated to the exact vanilla insert condition
 *    (clicked block is an empty jukebox); a non-insert click is cancelled and
 *    returns InteractionResult.PASS. Common (both sides) because the driving
 *    map variable is server-owned/synced but the glitch is client-side
 *    (mixins.chatoverhaul.instability.json, "required": false).
 *  - mixin/instability/GItchtimerupdateProcedureMixin +
 *    client/InstabilityWindowGuard: lets the INSTABILITY music-disc's full
 *    window-glitch sequence play out, then restores the player's real
 *    window and cancels the disc's forever-running procedure (it never
 *    restores itself). Recovery is keyed on the mod's own discPlayTicks
 *    counter (>= 5540, its own end-of-script constant) rather than window
 *    geometry or a timeout, so the effect always plays out in full; a fresh
 *    trigger in another world re-arms the guard. Records a pristine snapshot
 *    on a fresh trigger, recovers already-corrupted sessions from saved
 *    options. Client-side only (mixins.chatoverhaul.instability.json,
 *    "required": false).
 *  - mixin/wonderland/*TooltipMixin: removes the descriptions/tooltips from
 *    eight The Wonderland items (dark_cross, light_cross, silver_cross,
 *    silver_rosary_chestplate, gold_cross, broken_cross, ethereal_pillow,
 *    dreamcatcher) by cancelling each item's appendHoverText override; the
 *    items themselves, their recipes and their other tooltip lines
 *    (attributes, etc.) are untouched. Client-side only
 *    (mixins.chatoverhaul.wonderland.json, "required": false).
 *  - client/VersionOverlay, client/ChatOverhaulConfig: the dimension-aware
 *    HUD overlay and its (client) config.
 *  - config/ChatOverhaulServerConfig: the (server) config for the Elytra
 *    restriction radius.
 *  - quest/QuestDefinition, quest/QuestData, event/QuestSystemHandler,
 *    network/QuestSyncPacket, client/ClientQuestState,
 *    client/QuestHudOverlay, client/ClientQuestLifecycle: the quest system
 *    driven by the existing the_arg_container:quest_manager item. One active
 *    quest per player (fixed 7-quest order, deterministic), progress counted
 *    server-side via pickup/craft/smelt/kill events, state persisted in the
 *    player's own persistent NBT (survives death, disconnect, dimension
 *    changes, server restarts; shared across every quest_manager stack), a
 *    flat 500-XP reward granted exactly once on right-click of a completed
 *    quest before advancing, and a client-only top-right HUD line shown while
 *    the item is held in the main hand. No mixins are involved.
 *  - event/NoiseSupHandler: right-click the_arg_container:noise_sup consumes
 *    exactly one, plays minecraft:entity.player.burp, applies Speed II
 *    (amplifier 1, no particles) for 10s, and grants a 30s item cooldown
 *    (server-authoritative). No mixins involved.
 *
 * Both config classes reference no client-only classes (they're plain
 * ForgeConfigSpec), so registering them here in the common constructor is
 * safe on both physical sides - Forge only actually generates/loads each
 * file on the side its own ModConfig.Type applies to.
 */
@Mod(ChatOverhaul.MODID)
public class ChatOverhaul {
    public static final String MODID = "chatoverhaul";

    public ChatOverhaul() {
        // Must run before registerConfig: copies legacy chatoverhaul-*.toml
        // files to their DLTCore-*.toml names so existing values survive.
        ConfigMigration.run();
        ChatOverhaulNetwork.register();
        DLTCoreSounds.register(FMLJavaModLoadingContext.get().getModEventBus());
        com.jonathan.chatoverhaul.ritual.VoidCreature.register(FMLJavaModLoadingContext.get().getModEventBus());
        HubSkyfireFeature.register(FMLJavaModLoadingContext.get().getModEventBus());
        ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, ChatOverhaulConfig.SPEC,
                ConfigMigration.CLIENT_FILE);
        ModLoadingContext.get().registerConfig(ModConfig.Type.SERVER, ChatOverhaulServerConfig.SPEC,
                ConfigMigration.SERVER_FILE);
    }
}
