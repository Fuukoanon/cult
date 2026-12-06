package fuukoanon.cult;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import com.mojang.brigadier.arguments.StringArgumentType;
import static net.minecraft.commands.Commands.literal;
import static net.minecraft.commands.Commands.argument;
import fuukoanon.cult.Moods;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;

import fuukoanon.cult.MoodsSettings;

public class Commands {
    public static int setMoodCmd(CommandSourceStack src, final Moods m) {
            MoodsSettings.setMood(m);
            src.sendSuccess(() -> Component.literal("The Mood of the Gods: " + MoodsSettings.currentMood.displayType), true);
            return 1;
    }
}
