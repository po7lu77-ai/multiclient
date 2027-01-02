package dev.multiclient.menu;

import dev.multiclient.menu.Game.Key;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Zeichnet die HUD-Anzeigen (FPS, CPS, Koordinaten, Keystrokes ...). */
public final class Hud {
	public static final int[] COLORS = { 0xFFF8FAFC, 0xFF60A5FA, 0xFF38BDF8, 0xFFFBBF24, 0xFF4ADE80, 0xFFF472B6 };
	public static final String[] COLOR_KEYS = { "c.white", "c.blue", "c.cyan", "c.gold", "c.green", "c.pink" };
	private static final List<Module> ORDER = List.of(Modules.FPS, Modules.CPS, Modules.PING, Modules.SPEED, Modules.CLOCK, Modules.COORDS, Modules.KEYSTROKES);

	/** Eine gezeichnete Anzeige (für das Verschieben im HUD-Editor). */
	public record Box(Module m, int x, int y, int w, int h) {
		boolean contains(double mx, double my) { return mx >= x && mx < x + w && my >= y && my < y + h; }
	}

	/** Beim Bearbeiten: diese Anzeige hängt gerade an der Maus. */
	public record Drag(Module m, int x, int y) {}

	private Hud() {}

	public static boolean anyOn() {
		for (Module m : ORDER) if (m.on()) return true;
		return false;
	}

	/** edit == true: Rahmen zeichnen (HUD-Editor). drag: Anzeige, die gerade verschoben wird. */
	public static List<Box> draw(Canvas g, int W, int H, Drag drag, boolean edit, Module hover) {
		List<Box> out = new ArrayList<>();
		int stackY = 4;
		Game game = Core.game;
		for (Module m : ORDER) {
			if (!m.on()) continue;
			List<String> lines = m == Modules.KEYSTROKES ? null : lines(m, game);
			int w, h;
			if (lines == null) { w = ksWidth(); h = ksHeight(); }
			else {
				w = 0;
				for (String s : lines) w = Math.max(w, g.width(s));
				w += 8; h = lines.size() * 10 + 4;
			}
			int x, y;
			if (drag != null && drag.m() == m) { x = drag.x(); y = drag.y(); }
			else if (Core.cfg.has("hud." + m.id + ".ax")) {
				int ax = Core.cfg.integer("hud." + m.id + ".ax", 0), ay = Core.cfg.integer("hud." + m.id + ".ay", 0);
				int ox = Core.cfg.integer("hud." + m.id + ".ox", 4), oy = Core.cfg.integer("hud." + m.id + ".oy", 4);
				x = ax == 0 ? ox : W - w - ox;
				y = ay == 0 ? oy : H - h - oy;
			} else if (m == Modules.KEYSTROKES) { x = W - w - 4; y = H - h - 4; }
			else { x = 4; y = stackY; stackY += h + 2; }
			x = clamp(x, 0, Math.max(0, W - w));
			y = clamp(y, 0, Math.max(0, H - h));
			if (lines == null) keystrokes(g, x, y);
			else box(g, lines, x, y, w, h);
			if (edit) outline(g, x - 1, y - 1, w + 2, h + 2, m == hover || (drag != null && drag.m() == m) ? 0xFF38BDF8 : 0x9938BDF8);
			out.add(new Box(m, x, y, w, h));
		}
		return out;
	}

	/** Neue Position merken, am nächsten Bildschirmrand festgemacht. */
	public static void place(Module m, int x, int y, int w, int h, int W, int H) {
		boolean right = x + w / 2 > W / 2, bottom = y + h / 2 > H / 2;
		Core.cfg.set("hud." + m.id + ".ax", right ? 1 : 0);
		Core.cfg.set("hud." + m.id + ".ox", right ? W - x - w : x);
		Core.cfg.set("hud." + m.id + ".ay", bottom ? 1 : 0);
		Core.cfg.set("hud." + m.id + ".oy", bottom ? H - y - h : y);
	}

	public static void resetPositions() { Core.cfg.removePrefix("hud."); }

	private static List<String> lines(Module m, Game game) {
		List<String> l = new ArrayList<>();
		if (m == Modules.FPS) l.add(game.fps() + " FPS");
		else if (m == Modules.CPS) l.add(m.is("right") ? Modules.leftCps() + " | " + Modules.rightCps() + " CPS" : Modules.leftCps() + " CPS");
		else if (m == Modules.PING) { int p = game.ping(); l.add((p < 0 ? "?" : String.valueOf(p)) + " ms"); }
		else if (m == Modules.SPEED) l.add(L.t("h.bps", String.format(Locale.ROOT, "%.1f", Modules.speed())));
		else if (m == Modules.CLOCK) {
			LocalTime t = LocalTime.now();
			if (m.is("h24")) l.add(String.format(Locale.ROOT, "%02d:%02d", t.getHour(), t.getMinute()));
			else l.add(String.format(Locale.ROOT, "%d:%02d %s", (t.getHour() + 11) % 12 + 1, t.getMinute(), t.getHour() < 12 ? "AM" : "PM"));
		} else if (m == Modules.COORDS) {
			double[] p = game.pos();
			if (p == null) p = new double[3];
			l.add("X: " + (int) Math.floor(p[0]));
			l.add("Y: " + (int) Math.floor(p[1]));
			l.add("Z: " + (int) Math.floor(p[2]));
			if (m.is("facing")) {
				int d = Math.round(((game.yaw() % 360) + 360) % 360 / 90f) % 4;
				l.add(L.t("dir." + d));
			}
		}
		return l;
	}

	/** Farbe für eine Zeile: fest oder Regenbogen (Multi+). */
	static int color(int x, int y) {
		if (Modules.RAINBOW.on()) {
			double t = System.currentTimeMillis() / 1000.0 * Modules.RAINBOW.get("speed") * 0.25;
			return hsv((t + (x + y) / 200.0) % 1.0);
		}
		int i = Core.cfg.integer("hudColor", 0);
		return COLORS[clamp(i, 0, COLORS.length - 1)];
	}

	static int hsv(double h) {
		double r = Math.abs(h * 6 - 3) - 1, g = 2 - Math.abs(h * 6 - 2), b = 2 - Math.abs(h * 6 - 4);
		int R = (int) (clamp01(r) * 155 + 100), G = (int) (clamp01(g) * 155 + 100), B = (int) (clamp01(b) * 155 + 100);
		return 0xFF000000 | R << 16 | G << 8 | B;
	}

	private static double clamp01(double v) { return Math.max(0, Math.min(1, v)); }

	private static void box(Canvas g, List<String> lines, int x, int y, int w, int h) {
		if (Core.cfg.bool("hudBg", true)) rounded(g, x, y, x + w, y + h, 0x800A1220);
		for (int i = 0; i < lines.size(); i++) g.text(lines.get(i), x + 4, y + 3 + i * 10, color(x, y + i * 10));
	}

	// ------------------------------------------------------------ Keystrokes
	private static final int K = 20, GAP = 2;

	private static int ksWidth() { return K * 3 + GAP * 2; }

	private static int ksHeight() {
		int h = K * 2 + GAP;
		if (Modules.KEYSTROKES.is("mouse")) h += GAP + K;
		if (Modules.KEYSTROKES.is("space")) h += GAP + 10;
		return h;
	}

	private static void keystrokes(Canvas g, int x, int y) {
		Game game = Core.game;
		key(g, x + K + GAP, y, K, K, label(Key.FORWARD, "W"), game.down(Key.FORWARD));
		int y2 = y + K + GAP;
		key(g, x, y2, K, K, label(Key.LEFT, "A"), game.down(Key.LEFT));
		key(g, x + K + GAP, y2, K, K, label(Key.BACK, "S"), game.down(Key.BACK));
		key(g, x + 2 * (K + GAP), y2, K, K, label(Key.RIGHT, "D"), game.down(Key.RIGHT));
		int y3 = y2 + K + GAP;
		int full = ksWidth();
		if (Modules.KEYSTROKES.is("mouse")) {
			int half = (full - GAP) / 2;
			int l = Modules.leftCps(), r = Modules.rightCps();
			key(g, x, y3, half, K, l > 0 ? l + " CPS" : "LMB", game.down(Key.ATTACK));
			key(g, x + half + GAP, y3, full - half - GAP, K, r > 0 ? r + " CPS" : "RMB", game.down(Key.USE));
			y3 += K + GAP;
		}
		if (Modules.KEYSTROKES.is("space")) {
			boolean d = game.down(Key.JUMP);
			rounded(g, x, y3, x + full, y3 + 10, d ? 0xE6F8FAFC : 0x800A1220);
			int c = d ? 0xFF0A192F : color(x, y3);
			g.fill(x + full / 2 - 10, y3 + 4, x + full / 2 + 10, y3 + 6, c);
		}
	}

	private static String label(Key k, String s) { return s; }

	private static void key(Canvas g, int x, int y, int w, int h, String s, boolean down) {
		rounded(g, x, y, x + w, y + h, down ? 0xE6F8FAFC : 0x800A1220);
		g.text(s, x + (w - g.width(s)) / 2, y + (h - 8) / 2, down ? 0xFF0A192F : color(x, y));
	}

	// ------------------------------------------------------------ Hilfen
	static void rounded(Canvas g, int x1, int y1, int x2, int y2, int c) {
		g.fill(x1 + 1, y1, x2 - 1, y2, c);
		g.fill(x1, y1 + 1, x1 + 1, y2 - 1, c);
		g.fill(x2 - 1, y1 + 1, x2, y2 - 1, c);
	}

	static void outline(Canvas g, int x, int y, int w, int h, int c) {
		g.fill(x, y, x + w, y + 1, c);
		g.fill(x, y + h - 1, x + w, y + h, c);
		g.fill(x, y + 1, x + 1, y + h - 1, c);
		g.fill(x + w - 1, y + 1, x + w, y + h - 1, c);
	}

	static int clamp(int v, int lo, int hi) { return Math.max(lo, Math.min(hi, v)); }
}
