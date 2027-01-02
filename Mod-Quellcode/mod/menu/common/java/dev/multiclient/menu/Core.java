package dev.multiclient.menu;

/** Verbindet das Menü mit der jeweiligen Minecraft-Version. */
public final class Core {
	public static Game game;
	public static Config cfg;
	/** Während das HUD bearbeitet wird, zeichnet das Menü das HUD selbst. */
	public static boolean editingHud;
	/** Nur für die Vorschau. */
	public static Boolean plusOverride;

	private Core() {}

	public static void init(Game g) {
		game = g;
		cfg = Config.load(g.gameDir());
	}

	public static void tick() {
		try { Modules.tick(); } catch (Throwable ignored) {}
	}

	public static void drawHud(Canvas c, int w, int h) {
		if (editingHud) return;
		try { Modules.sampleClicks(); Hud.draw(c, w, h, null, false, null); } catch (Throwable ignored) {}
	}

	public static boolean isPlus() {
		if (plusOverride != null) return plusOverride;
		String n = game == null ? null : game.playerName();
		dev.multiclient.Players.Entry e = dev.multiclient.Players.get(n);
		return e != null && "plus".equals(e.badge());
	}
}
