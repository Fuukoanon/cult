package fuukoanon.cult;

public class MoodsSettings {
    public static Moods currentMood = Moods.INDIFFERENT;

    static Moods getMood() {
        return currentMood;
    }

    static void setMood(final Moods m) {
        currentMood = m;
    }
}
