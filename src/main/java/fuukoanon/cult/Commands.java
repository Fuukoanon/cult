package fuukoanon.cult;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;

public class Commands {
    public static int setMoodCmd(CommandSourceStack src, final Moods m) {
            MoodsSettings.setMood(m);
            src.sendSuccess(() -> Component.literal("The Mood of the Gods changed to " + MoodsSettings.currentMood.displayType), true);
            return 1;
    }
}
