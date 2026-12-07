package fuukoanon.cult.items;
import net.fabricmc.fabric.api.advancement.v1.FabricAdvancementBuilder;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.function.Function;

public final class CultBook {
    public static Item CULT_BOOK;
    public static CreativeModeTab CULT_TAB;
    public static final ResourceKey<CreativeModeTab> CULT_TAB_KEY = ResourceKey.create(
            Registries.CREATIVE_MODE_TAB,
            Identifier.fromNamespaceAndPath("cult", "cult_book")
    );


    public static void initialize() {
        CULT_BOOK = Registry.register(
                BuiltInRegistries.ITEM,
                Identifier.fromNamespaceAndPath("cult", "cult_book"),
                new Item(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("cult", "cult_book"))))

        );

        CULT_TAB = FabricCreativeModeTab.builder()
                .icon(() -> new ItemStack(CULT_BOOK))
                .title(Component.literal("Cult"))
                .displayItems((params, output) -> output.accept(CULT_BOOK))
                .build();

        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, CULT_TAB_KEY, CULT_TAB);
    }
}
