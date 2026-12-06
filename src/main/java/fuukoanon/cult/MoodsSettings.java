package fuukoanon.cult;

import fuukoanon.cult.Moods;

public class MoodsSettings {
    public static Moods currentMood = Moods.INDIFFERENT;
    static void setMood(final Moods m) {
        currentMood = m;
    }
    static Moods getMood() {
        return currentMood;
    }
}
