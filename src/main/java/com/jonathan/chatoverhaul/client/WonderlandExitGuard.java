package com.jonathan.chatoverhaul.client;

import com.jonathan.chatoverhaul.ChatOverhaul;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.system.Platform;

import java.util.Set;

@Mod.EventBusSubscriber(modid = ChatOverhaul.MODID, value = Dist.CLIENT)
public final class WonderlandExitGuard {
    private static final Set<ResourceLocation> ENCOUNTERS = Set.of(
            new ResourceLocation("the_wonderland:wondertree_chasing"),
            new ResourceLocation("the_wonderland:yourmind_chase"),
            new ResourceLocation("the_wonderland:err_66"),
            new ResourceLocation("the_wonderland:the_eye_chasing"),
            new ResourceLocation("the_wonderland:blue_eye_chasing"),
            new ResourceLocation("the_wonderland:the_red_eye_chasing"),
            new ResourceLocation("the_wonderland:the_entity_chasing"),
            new ResourceLocation("the_wonderland:the_sphere_chase"),
            new ResourceLocation("thebrokenscript:siluet_chase"),
            new ResourceLocation("thebrokenscript:integrity_bossfight"),
            new ResourceLocation("thebrokenscript:the_broken_end"),
            new ResourceLocation("thebrokenscript:circuit"),
            new ResourceLocation("thebrokenscript:nothingiswatchingchase"),
            new ResourceLocation("the_arg_container:evil_user_0"));
    private static LocalPlayer checkedPlayer;
    private static int ticksUntilCheck;
    private static boolean nearby;
    private static boolean warned;
    private static volatile boolean alertOpen;

    private WonderlandExitGuard() {}

    public static boolean inEncounter() {
        LocalPlayer player = Minecraft.getInstance().player;
        return nearby && player != null && player == checkedPlayer && player.isAlive()
                && !player.isRemoved() && player.level() == Minecraft.getInstance().level;
    }

    @SubscribeEvent
    public static void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || mc.level == null || player.level() != mc.level
                || !player.isAlive() || player.isRemoved()) {
            checkedPlayer = null;
            nearby = false;
            return;
        }
        if (player != checkedPlayer || --ticksUntilCheck <= 0) {
            checkedPlayer = player;
            ticksUntilCheck = 4;
            int radius = ChatOverhaulConfig.ENCOUNTER_RADIUS.get();
            nearby = !mc.level.getEntities(player, player.getBoundingBox().inflate(radius),
                    entity -> entity.isAlive() && !entity.isRemoved()
                            && entity.distanceToSqr(player) <= radius * radius
                            && ENCOUNTERS.contains(ForgeRegistries.ENTITY_TYPES.getKey(entity.getType()))).isEmpty();
        }
        if (mc.screen instanceof ChatScreen && WonderlandChatRestriction.blocksPlayerChat()) {
            mc.setScreen(null);
            WonderlandChatRestriction.showBlockedFeedback();
        }
    }

    @SubscribeEvent
    public static void onOpening(ScreenEvent.Opening event) {
        if (event.getNewScreen() instanceof ChatScreen && WonderlandChatRestriction.blocksPlayerChat()) {
            event.setCanceled(true);
            WonderlandChatRestriction.showBlockedFeedback();
        }
    }

    public static boolean restrictExit() {
        Minecraft mc = Minecraft.getInstance();
        return mc.player != null && mc.level != null && (inEncounter()
                || "the_wonderland".equals(mc.player.level().dimension().location().getNamespace()));
    }

    // Only the first request in a continuous restriction is intercepted. Dismissing
    // the alert never rearms it, and another close can proceed even while it is open.
    public static void warnOnClose() {
        if (Platform.get() != Platform.WINDOWS) return;
        Minecraft mc = Minecraft.getInstance();
        if (!mc.isRunning() || !restrictExit()) {
            warned = false;
            return;
        }
        if (warned || alertOpen) return;
        long handle = mc.getWindow().getWindow();
        if (handle == 0L || !GLFW.glfwWindowShouldClose(handle)
                || GLFW.glfwGetKey(handle, GLFW.GLFW_KEY_LEFT_ALT) == GLFW.GLFW_PRESS
                || GLFW.glfwGetKey(handle, GLFW.GLFW_KEY_RIGHT_ALT) == GLFW.GLFW_PRESS) return;

        warned = true;
        alertOpen = true;
        try {
            Thread alert = new Thread(() -> {
                try {
                    FakeLwjglAlert.showMessage("<o>");
                } finally {
                    alertOpen = false;
                }
            }, "DLTCore-WonderlandExitAlert");
            alert.setDaemon(true);
            alert.start();
        } catch (RuntimeException unavailable) {
            alertOpen = false;
            return;
        }
        GLFW.glfwSetWindowShouldClose(handle, false);
    }

    public static Button leaveButton(PauseScreen screen) {
        for (var listener : screen.children()) {
            if (listener instanceof Button button
                    && button.getMessage().getContents() instanceof TranslatableContents translated) {
                String key = translated.getKey();
                if ("menu.returnToMenu".equals(key) || "menu.disconnect".equals(key) || "menu.quit".equals(key)) {
                    return button;
                }
            }
        }
        return null;
    }
}
