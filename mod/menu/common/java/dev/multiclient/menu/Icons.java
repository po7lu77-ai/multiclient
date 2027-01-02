package dev.multiclient.menu;

import java.util.HashMap;
import java.util.Map;

/** Kleine 16x16-Pixelbilder für die Mods, im Code gezeichnet (kein Bild nötig, läuft in jeder Version). */
public final class Icons {
	private static final Map<String, int[]> CACHE = new HashMap<>();
	static final int A = 0xFF38BDF8, B = 0xFF2563EB, W = 0xFFF8FAFC, G = 0xFF94A3B8, D = 0xFF334155,
			Y = 0xFFFBBF24, O = 0xFFF97316, R = 0xFFEF4444, GR = 0xFF22C55E, P = 0xFFA855F7, PK = 0xFFEC4899, C = 0xFF22D3EE;

	private Icons() {}

	public static int[] get(String id) {
		return CACHE.computeIfAbsent(id, Icons::make);
	}

	/** Zeichnet ein Bild mit 16x16 Pixeln, jeder Pixel scale x scale groß. dim = abgedunkelt. */
	public static void draw(Canvas g, String id, int x, int y, int scale, boolean dim) {
		int[] px = get(id);
		for (int row = 0; row < 16; row++) {
			int col = 0;
			while (col < 16) {
				int c = px[row * 16 + col];
				int start = col;
				while (col < 16 && px[row * 16 + col] == c) col++;
				if ((c >>> 24) == 0) continue;
				if (dim) c = dim(c);
				g.fill(x + start * scale, y + row * scale, x + col * scale, y + row * scale + scale, c);
			}
		}
	}

	private static int dim(int c) {
		int r = (c >> 16) & 255, gg = (c >> 8) & 255, b = c & 255;
		int l = (r * 3 + gg * 6 + b) / 10;
		r = (r + l * 2) / 3 * 55 / 100; gg = (gg + l * 2) / 3 * 55 / 100; b = (b + l * 2) / 3 * 60 / 100;
		return 0xFF000000 | r << 16 | gg << 8 | b;
	}

	// ------------------------------------------------------------ kleine Zeichenhilfen
	private static final class P16 {
		final int[] px = new int[256];
		void set(int x, int y, int c) { if (x >= 0 && y >= 0 && x < 16 && y < 16) px[y * 16 + x] = c; }
		void rect(int x1, int y1, int x2, int y2, int c) { for (int y = y1; y <= y2; y++) for (int x = x1; x <= x2; x++) set(x, y, c); }
		void disc(double cx, double cy, double r, int c) {
			for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) if (Math.hypot(x + .5 - cx, y + .5 - cy) <= r) set(x, y, c);
		}
		void ring(double cx, double cy, double r1, double r2, int c) {
			for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) {
				double d = Math.hypot(x + .5 - cx, y + .5 - cy);
				if (d >= r1 && d <= r2) set(x, y, c);
			}
		}
		void line(double x1, double y1, double x2, double y2, double w, int c) {
			for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) {
				double px0 = x + .5, py0 = y + .5, dx = x2 - x1, dy = y2 - y1;
				double t = Math.max(0, Math.min(1, ((px0 - x1) * dx + (py0 - y1) * dy) / (dx * dx + dy * dy)));
				if (Math.hypot(px0 - (x1 + t * dx), py0 - (y1 + t * dy)) <= w / 2) set(x, y, c);
			}
		}
	}

	private static int[] make(String id) {
		P16 p = new P16();
		switch (id) {
			case "autosprint" -> {
				p.line(3, 3, 8, 8, 2.2, A); p.line(8, 8, 3, 13, 2.2, A);
				p.line(8, 3, 13, 8, 2.2, W); p.line(13, 8, 8, 13, 2.2, W);
			}
			case "fullbright" -> {
				for (int i = 0; i < 8; i++) {
					double a = i * Math.PI / 4;
					p.line(8 + Math.cos(a) * 5.2, 8 + Math.sin(a) * 5.2, 8 + Math.cos(a) * 7.2, 8 + Math.sin(a) * 7.2, 1.4, Y);
				}
				p.disc(8, 8, 3.9, Y); p.disc(8, 8, 2.3, 0xFFFDE68A);
			}
			case "zoom" -> {
				p.line(9.5, 9.5, 14, 14, 2.6, G);
				p.disc(6.5, 6.5, 4.8, W); p.disc(6.5, 6.5, 3.4, B); p.disc(5.6, 5.6, 1.2, A);
			}
			case "fps" -> {
				p.rect(1, 14, 14, 14, G);
				p.rect(2, 9, 4, 13, A); p.rect(6, 6, 8, 13, A); p.rect(10, 2, 12, 13, GR);
			}
			case "cps" -> {
				p.line(8, 5.5, 8, 10.5, 10, W);
				for (int y = 0; y < 7; y++) for (int x = 0; x < 8; x++) if (p.px[y * 16 + x] != 0) p.set(x, y, A);
				p.rect(8, 1, 8, 7, D); p.rect(3, 7, 12, 7, D);
			}
			case "ping" -> {
				p.rect(1, 11, 3, 14, GR); p.rect(5, 8, 7, 14, GR); p.rect(9, 5, 11, 14, GR); p.rect(13, 2, 15, 14, D);
			}
			case "coords" -> {
				p.line(8, 14.5, 4, 8, 2.2, R); p.line(8, 14.5, 12, 8, 2.2, R);
				p.disc(8, 6.5, 5, R); p.disc(8, 6.5, 2.2, W);
			}
			case "speed" -> {
				for (int y = 0; y < 11; y++) for (int x = 0; x < 16; x++) {
					double d = Math.hypot(x + .5 - 8, y + .5 - 10), a = Math.atan2(y + .5 - 10, x + .5 - 8);
					if (d >= 5.4 && d <= 7.4) p.set(x, y, a > -Math.PI / 3 ? R : a > -Math.PI * 2 / 3 ? Y : GR);
				}
				p.line(8, 10, 11.5, 5, 1.6, W); p.disc(8, 10, 1.8, W);
			}
			case "clock" -> {
				p.disc(8, 8, 7, W); p.disc(8, 8, 5.6, 0xFF0F172A);
				p.line(8, 8, 8, 4, 1.5, A); p.line(8, 8, 11, 9.5, 1.5, W); p.set(7, 7, W);
			}
			case "keystrokes" -> {
				p.rect(5, 1, 10, 6, G); p.rect(6, 2, 9, 5, D); p.rect(7, 3, 8, 4, W);
				p.rect(0, 8, 4, 13, A); p.rect(1, 9, 3, 12, B);
				p.rect(5, 8, 10, 13, G); p.rect(6, 9, 9, 12, D);
				p.rect(11, 8, 15, 13, G); p.rect(12, 9, 14, 12, D);
			}
			case "itemstyles" -> {
				for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) {
					double d = Math.abs(x + .5 - 8) + Math.abs(y + .5 - 8);
					if (d <= 7) p.set(x, y, d <= 3 ? PK : (x + y) % 5 == 0 ? 0xFFF0ABFC : P);
				}
				p.line(8, 2, 8, 14, 1, 0xFFF5D0FE);
			}
			case "rainbow" -> {
				int[] cols = { R, O, Y, GR, A, P };
				for (int i = 0; i < cols.length; i++) p.ring(8, 13, 7.6 - i * 1.15, 8.7 - i * 1.15, cols[i]);
				p.rect(0, 13, 15, 15, 0);
			}
			case "logo" -> {
				p.rect(1, 1, 14, 14, A); p.set(1, 1, 0); p.set(14, 1, 0); p.set(1, 14, 0); p.set(14, 14, 0);
				p.rect(4, 4, 5, 11, 0xFF0A192F); p.rect(10, 4, 11, 11, 0xFF0A192F);
				p.rect(6, 5, 6, 7, 0xFF0A192F); p.rect(9, 5, 9, 7, 0xFF0A192F); p.rect(7, 7, 8, 9, 0xFF0A192F);
			}
			default -> p.disc(8, 8, 6, G);
		}
		return p.px;
	}
}
