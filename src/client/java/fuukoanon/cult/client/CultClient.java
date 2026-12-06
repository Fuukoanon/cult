package fuukoanon.cult.client;


import fuukoanon.cult.Moods;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;

import  fuukoanon.cult.Moods;
import  fuukoanon.cult.MoodsSettings;

import static fuukoanon.cult.MoodsSettings.currentMood;

public class CultClient implements ClientModInitializer {

    private static final String godsMoodUIDescription = "The Mood of the Gods: ";
    private static final int ui_pos_x = 4;
    private static final int ui_pos_y = 4;

    @Override
    public void onInitializeClient() {
        HudElementRegistry.attachElementBefore(
                VanillaHudElements.CHAT,
                Identifier.fromNamespaceAndPath("cult", "misery"),
                CultClient::renderMood
        );
    }

    private static void renderMood(GuiGraphicsExtractor graphics, DeltaTracker tickCounter) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null) return;
        if (client.gui.hud.isHidden()) return;
        String text = godsMoodUIDescription.concat(currentMood.displayType);
        int color = 0xff000000 | MoodsSettings.currentMood.color; // Make it actually visible
        graphics.text(client.font, text, ui_pos_x, ui_pos_y, color, true);}
}