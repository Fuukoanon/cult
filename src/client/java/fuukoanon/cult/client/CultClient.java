package fuukoanon.cult.client;


import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.resources.Identifier;

public class CultClient implements ClientModInitializer {
    public void onInitializeClient() {
        HudElementRegistry.attachElementBefore(
                VanillaHudElements.CHAT,
                Identifier.fromNamespaceAndPath("cult", "mood"),
                (graphics, tickCounter) -> UIMoods.INSTANCE.render(graphics, tickCounter)
        );

        HudElementRegistry.attachElementBefore(
                VanillaHudElements.CHAT,
                Identifier.fromNamespaceAndPath("cult", "followership"),
                (graphics, tickCounter) -> UIFollowership.INSTANCE.render(graphics, tickCounter)
        );
    }
}