package dev.multiclient.menu;

/** Zeichenfläche der jeweiligen Minecraft-Version. Farben immer als ARGB mit Deckkraft. */
public interface Canvas {
	void fill(int x1, int y1, int x2, int y2, int color);
	void text(String s, int x, int y, int color);
	int width(String s);
}
