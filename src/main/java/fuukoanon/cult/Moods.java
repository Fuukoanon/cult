package fuukoanon.cult;

public enum Moods {
    WRATHFUL("Wrathful", 0xff5555),
    INDIFFERENT("Indifferent", 0xaaaaaa),
    PLEASED("Pleased", 0x55ff55);

    public final String displayType;
    public final int color;

    Moods(String displayType, int color) {
        this.displayType = displayType;
        this.color = color;
    }
}
