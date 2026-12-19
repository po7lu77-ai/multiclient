package dev.itemstyles;

import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Inhalt und Zeichnen des Item-Styles-Menüs, unabhängig von der Minecraft-Version.
 * Jede Version stellt nur Knöpfe und Zeichenfläche bereit.
 */
public final class MenuModel {
	public static final int ACCENT = -1489568;
	private static final int PANEL = -1072689128;
	private static final int CELL = 36;
	private static final int GAP = 4;
	private static final int LEFT_W = 110;
	private static final int TOP = 32;

	/** Zeichenfläche der jeweiligen Minecraft-Version. */
	public interface Canvas {
		void fill(int x1, int y1, int x2, int y2, int color);
		void text(String s, int x, int y, int color);
		int width(String s);
	}

	/** Ein Knopf, den die jeweilige Version anlegt. */
	public record ButtonSpec(String label, int x, int y, int w, int h, boolean active, Runnable onPress) {}

	private static StyleCategory current = StyleCategory.CRYSTALS;
	private final Map<StyleCategory, Style> pending = StyleConfig.snapshot();
	private final Map<String, int[]> previewCache = new HashMap<>();
	private final Map<StyleCategory, int[]> iconCache = new HashMap<>();
	private volatile String status = "";
	private int gridX, gridY, cols;

	/** Liefert alle Knöpfe. rebuild baut das Menü neu, close schließt es. */
	public List<ButtonSpec> buttons(int width, int height, Runnable rebuild, Runnable close) {
		List<ButtonSpec> out = new ArrayList<>();
		int y = TOP;
		for (StyleCategory cat : StyleCategory.values()) {
			out.add(new ButtonSpec(cat.displayName, 10, y, LEFT_W, 14, cat != current, () -> { current = cat; rebuild.run(); }));
			y += 15;
		}
		gridX = 134;
		gridY = 46;
		cols = Math.max(1, (width - gridX - 10) / (CELL + GAP));
		Style[] styles = Style.values();
		for (int i = 0; i < styles.length; ++i) {
			Style style = styles[i];
			int cx = gridX + i % cols * (CELL + GAP);
			int cy = gridY + i / cols * (CELL + GAP);
			out.add(new ButtonSpec("", cx, cy, CELL, CELL, true, () -> { pending.put(current, style); status = "Nicht angewendet"; }));
		}
		int by = height - 26;
		out.add(new ButtonSpec("Anwenden", width - 10 - 90, by, 90, 20, true, this::apply));
		out.add(new ButtonSpec("Alles zur\u00fccksetzen", width - 10 - 90 - 6 - 110, by, 110, 20, true, () -> {
			for (StyleCategory c : StyleCategory.values()) pending.put(c, Style.STANDARD);
			status = "Nicht angewendet";
		}));
		out.add(new ButtonSpec("Fertig", 10, by, LEFT_W, 20, true, close));
		return out;
	}

	private void apply() {
		StyleConfig.setAll(pending);
		PackBuilder.applyAsync(Map.copyOf(pending), s -> status = s);
	}

	public void drawBackground(Canvas g, int width, int height) {
		g.fill(4, 8, width - 4, height - 32, PANEL);
		g.fill(4, 8, width - 4, 9, ACCENT);
		g.fill(126, TOP, 127, height - 40, 0x40FFFFFF);
	}

	public void drawForeground(Canvas g, int width, int height, double mx, double my) {
		g.text("Item Styles", 10, 14, ACCENT);
		long active = pending.values().stream().filter(s -> s != Style.STANDARD).count();
		g.text(active + " aktiv", width - 10 - g.width(active + " aktiv"), 14, -5592406);
		g.text(current.displayName + "  \u00b7  " + Style.values().length + " Styles", gridX, TOP, -1);
		Style chosen = pending.getOrDefault(current, Style.STANDARD);
		Style hovered = null;
		Style[] styles = Style.values();
		for (int i = 0; i < styles.length; ++i) {
			int cx = gridX + i % cols * (CELL + GAP);
			int cy = gridY + i / cols * (CELL + GAP);
			drawPreview(g, current, styles[i], cx + 2, cy + 2);
			if (styles[i] == chosen) border(g, cx - 1, cy - 1, CELL + 2, CELL + 2, ACCENT);
			if (mx >= cx && mx < cx + CELL && my >= cy && my < cy + CELL) hovered = styles[i];
		}
		int rows = (styles.length + cols - 1) / cols;
		int infoY = gridY + rows * (CELL + GAP) + 4;
		String info = hovered != null ? hovered.displayName : "Gew\u00e4hlt: " + chosen.displayName;
		g.text(info, gridX, infoY, -1);
		g.text("Klick = ausw\u00e4hlen, dann Anwenden", gridX, infoY + 11, -7829368);
		String st = PackBuilder.isBusy() ? "L\u00e4dt..." : status;
		if (!st.isEmpty()) g.text(st, 130, height - 20, st.startsWith("Angewendet") ? -11141257 : -13227);
	}

	private static void border(Canvas g, int x, int y, int w, int h, int color) {
		g.fill(x, y, x + w, y + 1, color);
		g.fill(x, y + h - 1, x + w, y + h, color);
		g.fill(x, y, x + 1, y + h, color);
		g.fill(x + w - 1, y, x + w, y + h, color);
	}

	private void drawPreview(Canvas g, StyleCategory cat, Style style, int x, int y) {
		int[] px = previewCache.computeIfAbsent(cat.name() + "/" + style.name(), k -> {
			int[] icon = icon(cat);
			return icon == null ? null : Recolor.apply(icon, 16, 16, style);
		});
		if (px == null) { g.fill(x, y, x + 32, y + 32, -13421773); return; }
		for (int row = 0; row < 16; ++row) {
			int col = 0;
			while (col < 16) {
				int c = px[row * 16 + col];
				int start = col;
				while (col < 16 && px[row * 16 + col] == c) ++col;
				if (c >>> 24 <= 8) continue;
				g.fill(x + start * 2, y + row * 2, x + col * 2, y + row * 2 + 2, c | 0xFF000000);
			}
		}
	}

	private int[] icon(StyleCategory cat) {
		return iconCache.computeIfAbsent(cat, c -> {
			try {
				BufferedImage img = VanillaTextures.read(c.iconPath);
				List<String> list;
				if (img == null && (list = VanillaTextures.byCategory().get(c)) != null && !list.isEmpty()) img = VanillaTextures.read(list.get(0));
				if (img == null) return null;
				int[] out = new int[256];
				int size = Math.min(img.getWidth(), img.getHeight());
				for (int yy = 0; yy < 16; ++yy)
					for (int xx = 0; xx < 16; ++xx)
						out[yy * 16 + xx] = img.getRGB(xx * size / 16, yy * size / 16);
				return out;
			} catch (Exception e) {
				return null;
			}
		});
	}
}
