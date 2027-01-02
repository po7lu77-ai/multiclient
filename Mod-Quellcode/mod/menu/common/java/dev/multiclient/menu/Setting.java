package dev.multiclient.menu;

/** Eine Einstellung einer Mod: Schalter, Zahl oder Auswahl. */
public record Setting(String id, Type type, int min, int max, int def, String[] choices) {
	public enum Type { BOOL, INT, CHOICE }

	public static Setting bool(String id, boolean def) { return new Setting(id, Type.BOOL, 0, 1, def ? 1 : 0, null); }
	public static Setting num(String id, int min, int max, int def) { return new Setting(id, Type.INT, min, max, def, null); }
	public static Setting choice(String id, int def, String... choices) { return new Setting(id, Type.CHOICE, 0, choices.length - 1, def, choices); }

	public String name() { return L.t("s." + id); }
}
