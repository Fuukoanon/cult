package fuukoanon.cult;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.animal.cow.Cow;
import net.minecraft.world.entity.animal.pig.Pig;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignText;
import net.minecraft.world.level.block.entity.SignTextSlot;
import java.util.List;

import fuukoanon.cult.Moods;

public class Cult implements ModInitializer {

    static final String sacrificeSignValue = "sacrifice";
    static final double divineWrathTriggerThreshold = 0.75;
    static final String wrathMsg = "You angered the gods. Sacrifice a suitable present for them or else expect their wrath";
    static final String indifferenceMsg = "The gods seem indifferent";
    public static Moods currentMood = Moods.INDIFFERENT;

    @Override
    public void onInitialize() {
        ServerTickEvents.END_LEVEL_TICK.register(level -> {
            if (level.dimension() == Level.OVERWORLD) {
                if (!level.isRaining()) {
                    level.getServer().setWeatherParameters(0, Integer.MAX_VALUE, true, true);
                }
            }
        });

        UseEntityCallback.EVENT.register((player, level, hand, entity, hitResult) -> {
            if (level.isClientSide())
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

                entity.discard();
                triggerDivineWrath(level, player);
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
    private void triggerDivineWrath(Level level, Player player) {
        if (level instanceof ServerLevel serverLevel) {
            if (!(serverLevel.getRandom().nextFloat() < divineWrathTriggerThreshold)){
                serverLevel.getServer().setWeatherParameters(0, Integer.MAX_VALUE, true, true);
                player.sendSystemMessage(Component.literal(wrathMsg));

                // note: only updates the integrated server
                currentMood = Moods.WRATHFUL;
            } else {
                player.sendSystemMessage(Component.literal(indifferenceMsg));
                currentMood = Moods.INDIFFERENT;
            }
        }
    }
}