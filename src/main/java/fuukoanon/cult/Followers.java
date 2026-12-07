package fuukoanon.cult;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.npc.villager.Villager;

import static fuukoanon.cult.Conversion.CONVERTED;

public class Followers {
    public static int count = 0;

    public static InteractionResult convinceVillager(
            final Player player,
            final Level level,
            final Entity entity,
            final InteractionHand hand
    ) {
        if (level.isClientSide() || hand != InteractionHand.MAIN_HAND)
            return InteractionResult.PASS;
        if (!(entity instanceof Villager villager))
            return InteractionResult.PASS;

        if (villager.hasAttached(CONVERTED)) {
            player.sendSystemMessage(
                    Component.translatable("cult.villager_debate.past_conversion").withStyle(ChatFormatting.GRAY)
            );
            return InteractionResult.PASS;
        }

        String[] villagerDiscussionLines = {
                "cult.villager_debate.villager.1",
                "cult.villager_debate.villager.2",
                "cult.villager_debate.villager.3",
                "cult.villager_debate.villager.4",
                "cult.villager_debate.villager.5"
        };
        String[] playerDiscussionLines = {
                "cult.villager_debate.player.1",
                "cult.villager_debate.player.2",
                "cult.villager_debate.player.3",
                "cult.villager_debate.player.4",
                "cult.villager_debate.player.5"
        };

        int vIndex = player.getRandom().nextInt(villagerDiscussionLines.length);
        int pIndex = player.getRandom().nextInt(playerDiscussionLines.length);

        player.sendSystemMessage(
                Component.translatable(villagerDiscussionLines[vIndex]).withStyle(ChatFormatting.GRAY)
        );

        player.sendSystemMessage(
                Component.translatable(playerDiscussionLines[pIndex]).withStyle(ChatFormatting.YELLOW)
        );

        boolean successProbability = player.getRandom().nextFloat() < 0.15f;

        if (successProbability) {
            player.sendSystemMessage(
                    Component.translatable("cult.villager_debate.success").withStyle(ChatFormatting.GOLD)
            );
            villager.setAttached(CONVERTED, true);
            villager.setCustomName(
                    Component.literal("CULTIST")
            );
            villager.setCustomNameVisible(true);
            villager.setPersistenceRequired();
            count++; // increase the count of followers

            MoodsSettings.currentMood = Moods.PLEASED;
        } else {
            player.sendSystemMessage(
                    Component.translatable("cult.villager_debate.failure").withStyle(ChatFormatting.RED)
            );
            MoodsSettings.currentMood = Moods.WRATHFUL;
        }
        return InteractionResult.SUCCESS;
    }

    void convinceVillagerToCult() {

    }
}
