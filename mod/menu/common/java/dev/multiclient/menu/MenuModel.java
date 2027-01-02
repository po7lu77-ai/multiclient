package dev.multiclient.menu;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Das Mod-Menü (Rechte Umschalttaste): Aussehen, Klicks und Seiten, unabhängig von der Minecraft-Version.
 * Die Version liefert nur Zeichenfläche, Mausposition, Klicks und das Suchfeld.
 */
public final class MenuModel {
	// Farben (Glas-Blau wie im Launcher)
	static final int PANEL = 0xEB0B1628, SIDE = 0xF2071020, EDGE = 0x5538BDF8, ACCENT = 0xFF38BDF8, TEXT = 0xFFF8FAFC,
			MUTED = 0xFF94A3B8, DIM = 0xFF64748B, TILE = 0xCC13223D, TILE_HOVER = 0xFF1A3152, BAR_OFF = 0xFF24324A,
			GOLD = 0xFFFBBF24, ROW = 0x8013223D, DANGER = 0xFFF87171;
	static final int SB = 100, TW = 62, TH = 52, GAP = 5;

	public enum Page { MODS, MODULE, SETTINGS, HUD }

	/** Fläche, die auf einen Klick reagiert. */
	private record Hot(int x1, int y1, int x2, int y2, Runnable left, Runnable right) {
		boolean in(double x, double y) { return x >= x1 && x < x2 && y >= y1 && y < y2; }
	}

	/** Stelle des Suchfelds (wird von der Version als echtes Textfeld angelegt). */
	public record Rect(int x, int y, int w, int h) {}

	private Page page = Page.MODS;
	private Module.Cat tab;
	private Module current;
	private String search = "";
	private int scroll;
	private String toast = "";
	private long toastAt;
	private boolean resetSure;
	private boolean closeRequested;
	private final List<Hot> hots = new ArrayList<>();
	private int mx, my, W, H;
	// HUD-Editor
	private List<Hud.Box> boxes = List.of();
	private Module dragging;
	private int dragOX, dragOY, dragW, dragH;

	// ------------------------------------------------------------ für die Version
	public Rect searchRect(int width, int height) {
		int pw = Math.min(width - 16, 460), ph = Math.min(height - 16, 264);
		int px = (width - pw) / 2, py = (height - ph) / 2;
		int sw = Math.min(120, pw - SB - 120);
		return new Rect(px + pw - 24 - sw + 14, py + 10, sw - 18, 10);
	}

	public boolean showSearch() { return page == Page.MODS; }
	public void setSearch(String s) { search = s == null ? "" : s; scroll = 0; }
	public boolean closeRequested() { return closeRequested; }
	public boolean editingHud() { return page == Page.HUD; }

	public void close() {
		Core.editingHud = false;
		Core.cfg.save();
	}

	public boolean click(int button) {
		if (page == Page.HUD && button == 0 && dragging == null) {
			for (Hot h : hots) if (h.in(mx, my)) { h.left().run(); return true; }
			for (int i = boxes.size() - 1; i >= 0; i--) {
				Hud.Box b = boxes.get(i);
				if (b.contains(mx, my)) {
					dragging = b.m(); dragOX = mx - b.x(); dragOY = my - b.y(); dragW = b.w(); dragH = b.h();
					return true;
				}
			}
			return false;
		}
		for (int i = hots.size() - 1; i >= 0; i--) {
			Hot h = hots.get(i);
			if (!h.in(mx, my)) continue;
			Runnable r = button == 1 ? h.right() : button == 0 ? h.left() : null;
			if (r != null) { r.run(); return true; }
			return false;
		}
		return false;
	}

	public void release() {
		if (dragging == null) return;
		int x = Hud.clamp(mx - dragOX, 0, Math.max(0, W - dragW)), y = Hud.clamp(my - dragOY, 0, Math.max(0, H - dragH));
		Hud.place(dragging, x, y, dragW, dragH, W, H);
		Core.cfg.save();
		dragging = null;
	}

	public void scroll(double amount) {
		if (page == Page.MODS) scroll -= (int) Math.signum(amount);
	}

	// ------------------------------------------------------------ Zeichnen
	public void draw(Canvas g, int width, int height, int mouseX, int mouseY) {
		W = width; H = height; mx = mouseX; my = mouseY;
		hots.clear();
		Core.editingHud = page == Page.HUD;
		if (page == Page.HUD) { drawHudEditor(g); return; }
		int pw = Math.min(W - 16, 460), ph = Math.min(H - 16, 264);
		int px = (W - pw) / 2, py = (H - ph) / 2;
		Hud.rounded(g, px, py, px + pw, py + ph, PANEL);
		Hud.outline(g, px, py, pw, ph, EDGE);
		g.fill(px + 1, py + 1, px + SB, py + ph - 1, SIDE);
		g.fill(px + SB, py + 1, px + SB + 1, py + ph - 1, 0x2238BDF8);
		drawSidebar(g, px, py, ph);
		// Schließen
		int cx = px + pw - 16, cy = py + 7;
		boolean hc = in(cx - 2, cy - 2, cx + 11, cy + 11);
		if (hc) Hud.rounded(g, cx - 3, cy - 3, cx + 11, cy + 11, 0x33F87171);
		cross(g, cx, cy, hc ? DANGER : MUTED);
		hots.add(new Hot(cx - 3, cy - 3, cx + 11, cy + 11, () -> closeRequested = true, null));
		int x0 = px + SB + 12, x1 = px + pw - 12;
		switch (page) {
			case MODS -> drawMods(g, x0, x1, px, py, pw, ph);
			case MODULE -> drawModule(g, x0, x1, py, ph);
			case SETTINGS -> drawSettings(g, x0, x1, py, ph);
			default -> {}
		}
		// Statuszeile
		boolean fresh = System.currentTimeMillis() - toastAt < 3500 && !toast.isEmpty();
		String st = fresh ? toast : page == Page.MODS ? L.t("hint") : "";
		if (!st.isEmpty()) g.text(fit(g, st, x1 - x0), x0, py + ph - 14, fresh ? TEXT : DIM);
	}

	private void drawSidebar(Canvas g, int px, int py, int ph) {
		Icons.draw(g, "logo", px + 9, py + 9, 1, false);
		g.text("MULTICLIENT", px + 29, py + 13, ACCENT);
		String[] keys = { "nav.mods", "nav.hud", "nav.settings" };
		Page[] pages = { Page.MODS, Page.HUD, Page.SETTINGS };
		int y = py + 38;
		for (int i = 0; i < keys.length; i++) {
			Page p = pages[i];
			boolean active = page == p || (p == Page.MODS && page == Page.MODULE);
			boolean hover = in(px + 5, y, px + SB - 5, y + 18);
			if (active) { Hud.rounded(g, px + 5, y, px + SB - 5, y + 18, 0x3338BDF8); g.fill(px + 5, y + 4, px + 7, y + 14, ACCENT); }
			else if (hover) Hud.rounded(g, px + 5, y, px + SB - 5, y + 18, 0x14FFFFFF);
			g.text(fit(g, L.t(keys[i]), SB - 20), px + 13, y + 5, active || hover ? TEXT : MUTED);
			hots.add(new Hot(px + 5, y, px + SB - 5, y + 18, () -> go(p), null));
			y += 21;
		}
		g.fill(px + 8, py + ph - 34, px + SB - 8, py + ph - 33, 0x2238BDF8);
		String name = Core.game.playerName();
		g.text(fit(g, name == null ? "Steve" : name, SB - 18), px + 10, py + ph - 27, TEXT);
		boolean plus = Core.isPlus();
		g.text(plus ? "Multi+" : L.t("free"), px + 10, py + ph - 16, plus ? GOLD : DIM);
	}

	private void go(Page p) {
		page = p; scroll = 0; resetSure = false;
		Core.editingHud = p == Page.HUD;
	}

	// ------------------------------------------------------------ Seite: Mods
	private List<Module> visible() {
		List<Module> out = new ArrayList<>();
		String q = search.trim().toLowerCase(Locale.ROOT);
		for (Module m : Modules.ALL) {
			if (tab != null && m.cat != tab) continue;
			if (!q.isEmpty() && !m.name().toLowerCase(Locale.ROOT).contains(q) && !m.id.contains(q)) continue;
			out.add(m);
		}
		return out;
	}

	private void drawMods(Canvas g, int x0, int x1, int px, int py, int pw, int ph) {
		g.text(L.t("nav.mods"), x0, py + 13, TEXT);
		// Suchfeld (der Text kommt vom echten Textfeld der Version)
		Rect r = searchRect(W, H);
		Hud.rounded(g, r.x() - 14, r.y() - 4, r.x() + r.w() + 4, r.y() + r.h() + 4, 0xFF0A1424);
		Hud.outline(g, r.x() - 14, r.y() - 4, r.w() + 18, r.h() + 8, search.isEmpty() ? 0x3338BDF8 : 0x8838BDF8);
		magnifier(g, r.x() - 10, r.y() + 1, MUTED);
		// Reiter
		Module.Cat[] cats = { null, Module.Cat.HUD, Module.Cat.GAME, Module.Cat.PLUS };
		String[] names = { "tab.all", "tab.hud", "tab.game", "tab.plus" };
		int tx = x0, ty = py + 31;
		for (int i = 0; i < cats.length; i++) {
			Module.Cat c = cats[i];
			int n = 0;
			for (Module m : Modules.ALL) if (c == null || m.cat == c) n++;
			String label = L.t(names[i]);
			String count = String.valueOf(n);
			int w = g.width(label) + 4 + g.width(count);
			boolean active = tab == c, hover = in(tx - 3, ty - 3, tx + w + 3, ty + 12);
			g.text(label, tx, ty, active || hover ? (c == Module.Cat.PLUS ? GOLD : TEXT) : MUTED);
			g.text(count, tx + g.width(label) + 4, ty, DIM);
			if (active) g.fill(tx, ty + 11, tx + w, ty + 13, c == Module.Cat.PLUS ? GOLD : ACCENT);
			hots.add(new Hot(tx - 3, ty - 3, tx + w + 3, ty + 13, () -> { tab = c; scroll = 0; }, null));
			tx += w + 14;
		}
		g.fill(x0, py + 45, x1, py + 46, 0x1838BDF8);
		// Kacheln
		List<Module> list = visible();
		int gy = py + 52, gb = py + ph - 20;
		int cols = Math.max(1, (x1 - x0 + GAP) / (TW + GAP));
		int rowsVisible = Math.max(1, (gb - gy + GAP) / (TH + GAP));
		int rows = (list.size() + cols - 1) / cols;
		scroll = Hud.clamp(scroll, 0, Math.max(0, rows - rowsVisible));
		if (list.isEmpty()) {
			String s = L.t("none");
			g.text(s, x0 + (x1 - x0 - g.width(s)) / 2, gy + 30, MUTED);
		}
		for (int i = scroll * cols; i < list.size() && i < (scroll + rowsVisible) * cols; i++) {
			int col = i % cols, row = i / cols - scroll;
			tile(g, list.get(i), x0 + col * (TW + GAP), gy + row * (TH + GAP));
		}
		if (rows > rowsVisible) {
			int trackH = rowsVisible * (TH + GAP) - GAP;
			int thumbH = Math.max(12, trackH * rowsVisible / rows);
			int thumbY = gy + (trackH - thumbH) * scroll / Math.max(1, rows - rowsVisible);
			g.fill(x1 + 4, gy, x1 + 6, gy + trackH, 0x2238BDF8);
			g.fill(x1 + 4, thumbY, x1 + 6, thumbY + thumbH, ACCENT);
		}
	}

	private void tile(Canvas g, Module m, int x, int y) {
		boolean hover = in(x, y, x + TW, y + TH);
		boolean locked = m.locked();
		Hud.rounded(g, x, y, x + TW, y + TH, hover ? TILE_HOVER : TILE);
		Hud.outline(g, x, y, TW, TH, hover ? 0x8838BDF8 : 0x1E38BDF8);
		Icons.draw(g, m.id, x + (TW - 32) / 2, y + 5, 2, locked);
		String name = fit(g, m.name(), TW - 6);
		g.text(name, x + (TW - g.width(name)) / 2, y + TH - 16, locked ? DIM : TEXT);
		int bar = m.action ? (locked ? BAR_OFF : GOLD) : m.on() ? ACCENT : BAR_OFF;
		g.fill(x + 1, y + TH - 4, x + TW - 1, y + TH - 1, bar);
		if (m.plus) {
			Hud.rounded(g, x + 3, y + 3, x + 12, y + 12, locked ? 0xFF4B3A12 : GOLD);
			plusSign(g, x + 5, y + 5, locked ? GOLD : 0xFF1C1405);
		}
		boolean hg = in(x + TW - 13, y + 1, x + TW - 1, y + 13);
		gear(g, x + TW - 10, y + 4, hg ? ACCENT : hover ? MUTED : DIM);
		hots.add(new Hot(x, y, x + TW, y + TH, () -> press(m), () -> open(m)));
		hots.add(new Hot(x + TW - 13, y + 1, x + TW - 1, y + 13, () -> open(m), () -> open(m)));
	}

	private void open(Module m) { current = m; page = Page.MODULE; }

	private void press(Module m) {
		if (m.locked()) { say(L.t("plusOnly")); return; }
		if (m.action) { runAction(m); return; }
		boolean v = !m.rawOn();
		m.set(v);
		Core.cfg.save();
		say(L.t(v ? "turnedOn" : "turnedOff", m.name()));
	}

	private void runAction(Module m) {
		if (m == Modules.ITEMSTYLES) {
			if (!Core.game.itemStylesInstalled()) { open(m); say(L.t("isMissing")); return; }
			Core.cfg.save();
			Core.game.openItemStyles();
		}
	}

	// ------------------------------------------------------------ Seite: eine Mod
	private void drawModule(Canvas g, int x0, int x1, int py, int ph) {
		Module m = current;
		if (m == null) { page = Page.MODS; return; }
		String back = "< " + L.t("back");
		boolean hb = in(x0 - 3, py + 9, x0 + g.width(back) + 3, py + 23);
		g.text(back, x0, py + 13, hb ? TEXT : ACCENT);
		hots.add(new Hot(x0 - 3, py + 9, x0 + g.width(back) + 3, py + 23, () -> page = Page.MODS, null));
		int y = py + 32;
		Hud.rounded(g, x0, y, x0 + 40, y + 40, TILE);
		Icons.draw(g, m.id, x0 + 4, y + 4, 2, m.locked());
		g.text(m.name(), x0 + 50, y + 5, TEXT);
		if (m.plus) g.text("Multi+", x0 + 50 + g.width(m.name()) + 6, y + 5, GOLD);
		int ly = y + 18;
		for (String line : wrap(g, m.desc(), x1 - x0 - 50)) { g.text(line, x0 + 50, ly, MUTED); ly += 10; }
		y += 50;
		boolean locked = m.locked();
		if (locked) {
			for (String line : wrap(g, L.t("plusOnly"), x1 - x0)) { g.text(line, x0, y, GOLD); y += 10; }
			y += 4;
		}
		if (m.action) {
			row(g, x0, x1, y, m.name());
			boolean ok = !locked && Core.game.itemStylesInstalled();
			button(g, x1 - 6, y + 3, L.t("open"), ok ? ACCENT : BAR_OFF, () -> { if (locked) say(L.t("plusOnly")); else runAction(m); });
			y += 24;
			if (!locked && !Core.game.itemStylesInstalled()) for (String line : wrap(g, L.t("isMissing"), x1 - x0)) { g.text(line, x0, y, MUTED); y += 10; }
			return;
		}
		row(g, x0, x1, y, L.t("enabled"));
		toggle(g, x1 - 6, y + 4, m.rawOn() && !locked, () -> press(m));
		y += 24;
		for (Setting s : m.settings) {
			row(g, x0, x1, y, s.name());
			int v = m.get(s.id());
			Runnable guard = locked ? () -> say(L.t("plusOnly")) : null;
			switch (s.type()) {
				case BOOL -> toggle(g, x1 - 6, y + 4, v != 0, guard != null ? guard : () -> { m.put(s.id(), v != 0 ? 0 : 1); Core.cfg.save(); });
				case INT -> stepper(g, x1 - 6, y + 4, m == Modules.ZOOM ? v + "x" : String.valueOf(v),
						guard != null ? guard : () -> { m.put(s.id(), Math.max(s.min(), v - 1)); Core.cfg.save(); },
						guard != null ? guard : () -> { m.put(s.id(), Math.min(s.max(), v + 1)); Core.cfg.save(); });
				case CHOICE -> stepper(g, x1 - 6, y + 4, L.t(s.choices()[v]),
						() -> { m.put(s.id(), (v + s.choices().length - 1) % s.choices().length); Core.cfg.save(); },
						() -> { m.put(s.id(), (v + 1) % s.choices().length); Core.cfg.save(); });
			}
			y += 24;
		}
		if (m == Modules.ZOOM) {
			row(g, x0, x1, y, L.t("keyZoom"));
			key(g, x1 - 6, y + 4, "C");
			y += 26;
			for (String line : wrap(g, L.t("keyHint"), x1 - x0)) { g.text(line, x0, y, DIM); y += 10; }
		}
	}

	// ------------------------------------------------------------ Seite: Einstellungen
	private void drawSettings(Canvas g, int x0, int x1, int py, int ph) {
		g.text(L.t("nav.settings"), x0, py + 13, TEXT);
		int y = py + 32;
		int ci = Hud.clamp(Core.cfg.integer("hudColor", 0), 0, Hud.COLORS.length - 1);
		row(g, x0, x1, y, L.t("hudColor"));
		int right = stepper(g, x1 - 6, y + 4, L.t(Hud.COLOR_KEYS[ci]),
				() -> { Core.cfg.set("hudColor", (ci + Hud.COLORS.length - 1) % Hud.COLORS.length); Core.cfg.save(); },
				() -> { Core.cfg.set("hudColor", (ci + 1) % Hud.COLORS.length); Core.cfg.save(); });
		Hud.rounded(g, right - 14, y + 6, right - 6, y + 14, Hud.COLORS[ci]);
		y += 24;
		row(g, x0, x1, y, L.t("hudBg"));
		boolean bg = Core.cfg.bool("hudBg", true);
		toggle(g, x1 - 6, y + 4, bg, () -> { Core.cfg.set("hudBg", !bg); Core.cfg.save(); });
		y += 24;
		row(g, x0, x1, y, L.t("keyMenu"));
		key(g, x1 - 6, y + 4, L.t("keyRShift"));
		y += 24;
		row(g, x0, x1, y, L.t("keyZoom"));
		key(g, x1 - 6, y + 4, "C");
		y += 26;
		for (String line : wrap(g, L.t("keyHint"), x1 - x0)) { g.text(line, x0, y, DIM); y += 10; }
		y += 6;
		String label = L.t(resetSure ? "resetSure" : "reset");
		button(g, x0 + g.width(label) + 16, y, label, resetSure ? DANGER : 0xFF7F1D1D, () -> {
			if (!resetSure) { resetSure = true; return; }
			Core.cfg.removePrefix("m.");
			Core.cfg.removePrefix("hud.");
			Core.cfg.remove("hudColor");
			Core.cfg.remove("hudBg");
			Core.cfg.save();
			resetSure = false;
			say(L.t("resetDone"));
		});
	}

	// ------------------------------------------------------------ Seite: HUD bearbeiten
	private void drawHudEditor(Canvas g) {
		Hud.Drag drag = null;
		if (dragging != null) drag = new Hud.Drag(dragging, Hud.clamp(mx - dragOX, 0, Math.max(0, W - dragW)), Hud.clamp(my - dragOY, 0, Math.max(0, H - dragH)));
		Module hover = null;
		for (Hud.Box b : boxes) if (b.contains(mx, my)) hover = b.m();
		// Hilfslinien in der Mitte
		g.fill(W / 2, 0, W / 2 + 1, H, 0x1438BDF8);
		g.fill(0, H / 2, W, H / 2 + 1, 0x1438BDF8);
		boxes = Hud.draw(g, W, H, drag, true, hover);
		String hint = Hud.anyOn() ? L.t("hudEditHint") : L.t("hudEmpty");
		String reset = L.t("resetPos"), done = L.t("done");
		int bw = g.width(hint) + g.width(reset) + g.width(done) + 60;
		int bx = (W - bw) / 2, by = 6;
		Hud.rounded(g, bx, by, bx + bw, by + 22, PANEL);
		Hud.outline(g, bx, by, bw, 22, EDGE);
		g.text(hint, bx + 10, by + 7, TEXT);
		int right = bx + bw - 6;
		right = button(g, right, by + 4, done, ACCENT, () -> go(Page.MODS)) - 6;
		button(g, right, by + 4, reset, BAR_OFF, () -> { Hud.resetPositions(); Core.cfg.save(); });
	}

	// ------------------------------------------------------------ Bausteine
	private void row(Canvas g, int x0, int x1, int y, String label) {
		Hud.rounded(g, x0, y, x1, y + 20, ROW);
		g.text(fit(g, label, (x1 - x0) / 2), x0 + 8, y + 6, TEXT);
	}

	/** Schalter, rechtsbündig bei xr. */
	private void toggle(Canvas g, int xr, int y, boolean on, Runnable click) {
		int x = xr - 22;
		boolean h = in(x - 2, y - 2, xr + 2, y + 14);
		Hud.rounded(g, x, y + 1, xr, y + 11, on ? ACCENT : h ? 0xFF3B4A63 : 0xFF2A364B);
		int kx = on ? xr - 9 : x + 2;
		Hud.rounded(g, kx, y + 3, kx + 7, y + 9, on ? 0xFF0A192F : TEXT);
		hots.add(new Hot(x - 2, y - 2, xr + 2, y + 14, click, null));
	}

	/** "<  Wert  >" bzw. "-  Wert  +", rechtsbündig. Gibt den linken Rand zurück. */
	private int stepper(Canvas g, int xr, int y, String value, Runnable minus, Runnable plus) {
		int vw = Math.max(44, g.width(value) + 10);
		int x = xr - 12 - vw - 12;
		smallButton(g, x, y, "<", minus);
		g.text(value, x + 12 + (vw - g.width(value)) / 2, y + 2, TEXT);
		smallButton(g, xr - 12, y, ">", plus);
		return x;
	}

	private void smallButton(Canvas g, int x, int y, String s, Runnable r) {
		boolean h = in(x, y, x + 12, y + 12);
		Hud.rounded(g, x, y, x + 12, y + 12, h ? 0xFF2B4A72 : 0xFF1B2B45);
		g.text(s, x + (12 - g.width(s)) / 2 + 1, y + 2, h ? TEXT : ACCENT);
		hots.add(new Hot(x, y, x + 12, y + 12, r, null));
	}

	/** Knopf, rechtsbündig bei xr. Gibt den linken Rand zurück. */
	private int button(Canvas g, int xr, int y, String s, int color, Runnable r) {
		int w = g.width(s) + 14, x = xr - w;
		boolean h = in(x, y, xr, y + 14);
		Hud.rounded(g, x, y, xr, y + 14, h ? lighten(color) : color);
		boolean dark = color == ACCENT || color == GOLD;
		g.text(s, x + 7, y + 3, dark ? 0xFF0A192F : TEXT);
		hots.add(new Hot(x, y, xr, y + 14, r, null));
		return x;
	}

	/** Taste als Kästchen anzeigen. */
	private void key(Canvas g, int xr, int y, String s) {
		int w = g.width(s) + 10, x = xr - w;
		Hud.rounded(g, x, y, xr, y + 12, 0xFF1B2B45);
		Hud.outline(g, x, y, w, 12, 0x5538BDF8);
		g.text(s, x + 5, y + 2, TEXT);
	}

	private static int lighten(int c) {
		int a = c >>> 24, r = Math.min(255, ((c >> 16) & 255) + 28), gg = Math.min(255, ((c >> 8) & 255) + 28), b = Math.min(255, (c & 255) + 28);
		return a << 24 | r << 16 | gg << 8 | b;
	}

	private static void gear(Canvas g, int x, int y, int c) {
		String[] p = { "..#.#..", ".#####.", "##...##", ".#...#.", "##...##", ".#####.", "..#.#.." };
		for (int r = 0; r < 7; r++) for (int i = 0; i < 7; i++) if (p[r].charAt(i) == '#') g.fill(x + i, y + r, x + i + 1, y + r + 1, c);
	}

	private static void plusSign(Canvas g, int x, int y, int c) {
		g.fill(x + 2, y, x + 3, y + 5, c);
		g.fill(x, y + 2, x + 5, y + 3, c);
	}

	private static void cross(Canvas g, int x, int y, int c) {
		for (int i = 0; i < 8; i++) { g.fill(x + i, y + i, x + i + 1, y + i + 1, c); g.fill(x + 7 - i, y + i, x + 8 - i, y + i + 1, c); }
	}

	private static void magnifier(Canvas g, int x, int y, int c) {
		String[] p = { ".###.", "#...#", "#...#", "#...#", ".###.", "....##", ".....#" };
		for (int r = 0; r < p.length; r++) for (int i = 0; i < p[r].length(); i++) if (p[r].charAt(i) == '#') g.fill(x + i, y + r, x + i + 1, y + r + 1, c);
	}

	private boolean in(int x1, int y1, int x2, int y2) { return mx >= x1 && mx < x2 && my >= y1 && my < y2; }

	private void say(String s) { toast = s; toastAt = System.currentTimeMillis(); }

	static String fit(Canvas g, String s, int w) {
		if (g.width(s) <= w) return s;
		while (s.length() > 1 && g.width(s + "...") > w) s = s.substring(0, s.length() - 1);
		return s + "...";
	}

	static List<String> wrap(Canvas g, String s, int w) {
		List<String> out = new ArrayList<>();
		StringBuilder line = new StringBuilder();
		for (String word : s.split(" ")) {
			String next = line.length() == 0 ? word : line + " " + word;
			if (g.width(next) > w && line.length() > 0) { out.add(line.toString()); line = new StringBuilder(word); }
			else line = new StringBuilder(next);
		}
		if (line.length() > 0) out.add(line.toString());
		return out;
	}
}
