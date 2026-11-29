package fuukoanon.cult;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.SignBlockEntity;
import net.minecraft.block.entity.SignText;
import net.minecraft.entity.passive.CowEntity;
import net.minecraft.entity.passive.PigEntity;
import net.minecraft.entity.passive.SheepEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class Cult implements ModInitializer {

    static final String sacrificeSignValue = "sacrifice";
    static final double divineWrathTriggerThreshold = 0.75;
    static final String wrathMsg = "You angered the gods. Sacrifice a suitable present for them or else expect their wrath":
    static final String indifferenceMsg = "The gods seem indifferent";

    @Override
    public void onInitialize() {
        UseEntityCallback.EVENT.register((player, world, hand, entity, hitResults) -> {
            if (world.isClient)
                return ActionResult.PASS;
            if (!(entity instanceof CowEntity || entity instanceof PigEntity || entity instanceof SheepEntity))
                return ActionResult.PASS;
            for (BlockPos pos : BlockPos.iterateOutwards(player.getBlockPos(), 3, 3, 3)) {
                if (!(world.getBlockState(pos).getBlock() instanceof ChestBlock))
                    continue;
                if (!hasSacrificeSign(world, pos))
                    continue;
                entity.discard();
                triggerDivineWrath(world, player);
                return ActionResult.SUCCESS;
            }
            return ActionResult.PASS;
        });
    }

    private boolean hasSacrificeSign(World world, BlockPos chestPos) {
        for (BlockPos offset : BlockPos.iterate(chestPos.add(-1, 0, -1), chestPos.add(1, 1, 1))) {
            BlockEntity be = world.getBlockEntity(offset);

            if (!(be instanceof SignBlockEntity sign))
                continue;

            SignText front = sign.getFrontText();
            // Check all 4 lines of the sign
            for (int i = 0; i < 4; i++) { // was i <= 4
                if (front.getMessage(i, false).getString().equalsIgnoreCase(sacrificeSignValue)) { // added missing ")"
                    return true;
                }
            }
        }
    }

    private void triggerDivineWrath(World world, PlayerEntity player) {
        if (world instanceof ServerWorld serverWorld) {
            if (serverWorld.random.nextFloat() < divineWrathTriggerThreshold) {
                serverWorld.setWeather(0, 6000, true, true);
                player.sendMessage(Text.literal(wrathMsg));
            } else {
                player.sendMessage(Text.literal(indifferenceMsg));
            }
        }
    }
}
