package com.jonathan.chatoverhaul.client;

import com.jonathan.chatoverhaul.ChatOverhaul;
import com.jonathan.chatoverhaul.registry.DLTCoreSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundSource;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientChatReceivedEvent;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ChatOverhaul.MODID, value = Dist.CLIENT)
public final class AuthorVoice {
    private static SoundInstance current;

    private AuthorVoice() {}

    // The server already remaps and deduplicates these system messages.
    // Each client hears exactly the lines delivered to it, including late joins.
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onDialogue(ClientChatReceivedEvent.System event) {
        if (event.isOverlay()) return;
        var line = switch (event.getMessage().getString()) {
            case "<author> You made it work, did you?" -> DLTCoreSounds.AUTHOR_QUESTION;
            case "<author> Technically you're not breaking anything, so we might as well let you be." -> DLTCoreSounds.AUTHOR_EXPLANATION;
            case "<author> Farewell." -> DLTCoreSounds.AUTHOR_FAREWELL;
            default -> null;
        };
        if (line == null) return;
        var sounds = Minecraft.getInstance().getSoundManager();
        if (current != null && sounds.isActive(current)) sounds.stop(current);
        current = new SimpleSoundInstance(line.get().getLocation(), SoundSource.VOICE,
                1.0F, 1.0F, SoundInstance.createUnseededRandom(), false, 0,
                SoundInstance.Attenuation.NONE, 0, 0, 0, true);
        sounds.play(current);
    }

    @SubscribeEvent
    public static void logout(ClientPlayerNetworkEvent.LoggingOut event) {
        if (current != null) Minecraft.getInstance().getSoundManager().stop(current);
        current = null;
    }
}
