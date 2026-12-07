package fuukoanon.cult.client;

import fuukoanon.cult.Followers;
import fuukoanon.cult.MoodsSettings;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public class UIElements {
    final String description;
    final int posX;
    final int posY;

    protected UIElements(String description, int posX, int posY) {
        this.description = description;
        this.posX = posX;
        this.posY = posY;
    }

    String getInfo() {
        return "No info given";
    }

    int getColor() {
        return 0xffffffff;
    }

    void render(GuiGraphicsExtractor graphics, DeltaTracker tickCounter) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null) return;
        if (client.gui.hud.isHidden()) return;
        if (MoodsSettings.currentMood == null) return;
        int color = 0xff000000 | getColor();
        String text = description.concat(getInfo());
        graphics.text(client.font, text, posX, posY, color, true);
    }
}

class UIMoods extends UIElements {
    static final UIMoods INSTANCE = new UIMoods();

    private UIMoods() {
        super("Mood of the Gods: ", 4, 4);
    }

    @Override
    String getInfo() {
        return MoodsSettings.currentMood.displayType;
    }

    @Override
    int getColor() {
        return MoodsSettings.currentMood.color;
    }
}

class UIFollowership extends UIElements {
    static final UIFollowership INSTANCE = new UIFollowership();

    private UIFollowership() {
        super("Followership: ", 4, 15);
    }

    @Override
    String getInfo() {
        return String.valueOf(Followers.count);
    }

    @Override
    int getColor() {
        return 0xffffff; // the whitest white
    }
}