package dev.itemstyles;

public enum Style {
    STANDARD("Standard", Kind.NONE, 0.0f),
    ROT("Rot", Kind.HUE, 0.0f),
    ORANGE("Orange", Kind.HUE, 25.0f),
    GOLD("Gold", Kind.HUE, 45.0f),
    GELB("Gelb", Kind.HUE, 58.0f),
    LIMETTE("Limette", Kind.HUE, 90.0f),
    GRUEN("Gr\u00fcn", Kind.HUE, 125.0f),
    MINT("Mint", Kind.HUE, 155.0f),
    TUERKIS("T\u00fcrkis", Kind.HUE, 175.0f),
    CYAN("Cyan", Kind.HUE, 190.0f),
    HIMMEL("Himmelblau", Kind.HUE, 205.0f),
    BLAU("Blau", Kind.HUE, 225.0f),
    INDIGO("Indigo", Kind.HUE, 250.0f),
    LILA("Lila", Kind.HUE, 275.0f),
    MAGENTA("Magenta", Kind.HUE, 300.0f),
    PINK("Pink", Kind.HUE, 325.0f),
    PASTELL("Pastell", Kind.PASTEL, 340.0f),
    EIS("Eis", Kind.ICE, 195.0f),
    SCHATTEN("Schatten", Kind.SHADOW, 0.0f),
    REGENBOGEN("Regenbogen", Kind.RAINBOW, 0.0f),
    INVERTIERT("Invertiert", Kind.INVERT, 0.0f);

    public final String displayName;
    public final Kind kind;
    public final float hue;

    private Style(String displayName, Kind kind, float hue) {
        this.displayName = displayName;
        this.kind = kind;
        this.hue = hue;
    }

    public static Style byName(String name) {
        for (Style s : Style.values()) {
            if (!s.name().equalsIgnoreCase(name)) continue;
            return s;
        }
        return STANDARD;
    }

    public static enum Kind {
        NONE,
        HUE,
        PASTEL,
        ICE,
        SHADOW,
        RAINBOW,
        INVERT;

    }
}

