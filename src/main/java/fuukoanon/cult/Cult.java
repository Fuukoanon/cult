package fuukoanon.cult;

import fuukoanon.cult.items.CultBook;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.animal.cow.Cow;
import net.minecraft.world.entity.animal.pig.Pig;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignText;
import net.minecraft.world.level.block.entity.SignTextSlot;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import org.spongepowered.asm.mixin.transformer.ClassInfo;

import java.util.List;

import static fuukoanon.cult.Commands.setMoodCmd;
import static fuukoanon.cult.MoodsSettings.currentMood;
import static net.minecraft.commands.Commands.literal;

public class Cult implements ModInitializer {

    static final String sacrificeSignValue = "sacrifice";
    static final double divineWrathTriggerThreshold = 0.75;
    static final String wrathMsg = "You angered the gods. Sacrifice a suitable present for them or else expect their wrath";
    static final String indifferenceMsg = "The gods seem indifferent";
    static final String pleasedMsg = "The gods are pleased with your deeds.";


    @Override
    public void onInitialize() {
        CultBook.initialize();

        ServerTickEvents.END_LEVEL_TICK.register(level -> {
            if (level.dimension() == Level.OVERWORLD) {
                if (!level.isRaining() && currentMood == Moods.WRATHFUL) {
                    level.getServer().setWeatherParameters(0, Integer.MAX_VALUE, true, true);
                }
            }
        });

        UseEntityCallback.EVENT.register((player, level, hand, entity, hitResult) -> {
            ItemStack stack = player.getItemInHand(hand);
            if (stack.is(CultBook.CULT_BOOK)) {
                InteractionResult result = Followers.convinceVillager(player, level, entity, hand);
                if (result != InteractionResult.PASS) {
                    return result;
                }
            }
            return InteractionResult.PASS;
        });

        CommandRegistrationCallback.EVENT.register((dispatcher, reg, env) ->
                dispatcher.register(literal("godmood")
                        .requires(source -> source.permissions().hasPermission(Permissions.COMMANDS_MODERATOR))
                        .then(literal("wrathful").executes(ctx -> setMoodCmd(ctx.getSource(), Moods.WRATHFUL)))
                        .then(literal("pleased").executes(ctx -> setMoodCmd(ctx.getSource(), Moods.PLEASED)))
                        .then(literal("indifferent").executes(ctx -> setMoodCmd(ctx.getSource(), Moods.INDIFFERENT)))
                )
        );

        UseEntityCallback.EVENT.register((player, level, hand, entity, hitResult) -> {
            if (level.isClientSide() && hand != InteractionHand.MAIN_HAND)
                return InteractionResult.PASS;

            if (!(entity instanceof Cow || entity instanceof Pig || entity instanceof Sheep))
                return InteractionResult.PASS;

            BlockPos center = player.blockPosition();
            for (BlockPos pos : BlockPos.betweenClosed(
                    center.offset(-3, -3, -3),
                    center.offset(3, 3, 3))) {

                if (!(level.getBlockState(pos).getBlock() instanceof ChestBlock))
                    continue;
                if (!hasSacrificeSign(level, pos))
                    continue;

                sacrificeAnimal(level, player, entity);
                return InteractionResult.SUCCESS;
            }
            return InteractionResult.PASS;
        });
    }

    private boolean hasSacrificeSign(Level level, BlockPos chestPos) {
        for (BlockPos offset : BlockPos.betweenClosed(
                chestPos.offset(-1, 0, -1),
                chestPos.offset(1, 1, 1))) {

            BlockEntity be = level.getBlockEntity(offset);
            if (!(be instanceof SignBlockEntity sign))
                continue;

            SignText front = sign.getText(SignTextSlot.FRONT);

            List<Component> messages = front.getMessages(false);
            for (Component message : messages) {
                if (message.getString().equalsIgnoreCase(sacrificeSignValue))
                    return true;
            }
        }
        return false;
    }
    private void sacrificeAnimal(Level level, Player player, Entity entity) {
        if (level instanceof ServerLevel serverLevel) {
            // After sacrificing the deities have been pleased for 20 minutes
            serverLevel.getServer().setWeatherParameters(0, 120000, false, false);

            LightningBolt lightning = EntityTypes.LIGHTNING_BOLT.create(level, EntitySpawnReason.TRIGGERED);
            if (lightning != null) {
                lightning.setPos(entity.getX(), entity.getY(), entity.getZ());
                level.addFreshEntity(lightning);
                entity.kill(serverLevel); // In case the lightning did not kill it
                //entity.discard();
                // The entity is not being discarded, since theoretically it should get killed by the lightning
            }
            player.sendSystemMessage(Component.literal(pleasedMsg).withStyle(ChatFormatting.BOLD, ChatFormatting.GOLD));
            MoodsSettings.setMood(Moods.PLEASED);
        }
    }
}