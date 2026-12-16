package com.jonathan.chatoverhaul.client;

import com.jonathan.chatoverhaul.ChatOverhaul;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ChatOverhaul.MODID, value = Dist.CLIENT)
public final class CreativeInventoryConfirmation extends Screen {
    private static final Component INSTRUCTION = Component.literal("\"Yes\" or \"No\" to confirm");
    private final LocalPlayer owner;
    private final CreativeModeInventoryScreen inventory;
    private EditBox answer;
    private Button confirm;
    private boolean accepting;

    private CreativeInventoryConfirmation(LocalPlayer owner, CreativeModeInventoryScreen inventory) {
        super(Component.literal("Affirm?"));
        this.owner = owner;
        this.inventory = inventory;
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onOpening(ScreenEvent.Opening event) {
        if (!(event.getNewScreen() instanceof CreativeModeInventoryScreen target)) return;
        Minecraft client = Minecraft.getInstance();
        LocalPlayer player = client.player;
        if (player == null || client.gameMode == null || !client.gameMode.hasInfiniteItems()) return;
        if (event.getCurrentScreen() instanceof CreativeInventoryConfirmation prompt
                && prompt.accepting && prompt.inventory == target && prompt.owner == player) return;

        // The Creative screen constructor already installed its menu before Forge fired Opening.
        if (player.containerMenu == target.getMenu()) player.containerMenu = player.inventoryMenu;
        event.setNewScreen(new CreativeInventoryConfirmation(player, target));
    }

    @Override
    protected void init() {
        int x = width / 2;
        int y = height / 2;
        String previous = answer == null ? "" : answer.getValue();
        answer = addRenderableWidget(new EditBox(font, x - 74, y - 1, 148, 20, INSTRUCTION));
        answer.setTextColor(0xFFFFFF);
        confirm = addRenderableWidget(Button.builder(Component.literal("Confirm"), button -> submit())
                .bounds(x - 45, y + 27, 90, 20).build());
        confirm.active = false;
        answer.setResponder(value -> confirm.active = "yes".equalsIgnoreCase(value) || "no".equalsIgnoreCase(value));
        answer.setValue(previous);
        setInitialFocus(answer);
    }

    private boolean eligible() {
        return minecraft.player == owner && owner.isAlive()
                && minecraft.gameMode != null && minecraft.gameMode.hasInfiniteItems();
    }

    private void submit() {
        if (!eligible() || "no".equalsIgnoreCase(answer.getValue())) {
            onClose();
            return;
        }
        if (!"yes".equalsIgnoreCase(answer.getValue())) return;
        accepting = true;
        owner.containerMenu = inventory.getMenu();
        try {
            minecraft.setScreen(inventory);
        } finally {
            accepting = false;
            if (minecraft.screen != inventory && owner.containerMenu == inventory.getMenu()) {
                owner.containerMenu = owner.inventoryMenu;
            }
        }
    }

    @Override
    public void tick() {
        if (!eligible()) onClose();
        else answer.tick();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        int x = width / 2;
        int y = height / 2;
        graphics.fill(0, 0, width, height, 0x99000000);
        graphics.fill(x - 88, y - 57, x + 88, y + 57, 0xFF101010);
        graphics.fill(x - 87, y - 56, x + 87, y + 56, 0xFF777777);
        graphics.fill(x - 87, y - 56, x + 86, y + 55, 0xFFFFFFFF);
        graphics.fill(x - 86, y - 55, x + 86, y + 55, 0xFFC6C6C6);
        graphics.drawString(font, title, x - font.width(title) / 2, y - 49, 0x404040, false);
        graphics.drawString(font, INSTRUCTION, x - 74, y - 13, 0x404040, false);
        super.render(graphics, mouseX, mouseY, partialTick);
        graphics.renderOutline(x - 75, y - 2, 150, 22, 0xFF909090);
    }
}
