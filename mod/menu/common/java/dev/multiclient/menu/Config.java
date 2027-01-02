package dev.multiclient.menu;

import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Speichert Mods und HUD-Positionen in config/multiclient-menu.properties. */
public final class Config {
	private final Path file;
	private final Properties p = new Properties();
	private boolean dirty;

	private Config(Path file) { this.file = file; }

	public static Config load(Path gameDir) {
		Config c = new Config(gameDir.resolve("config").resolve("multiclient-menu.properties"));
		try (Reader r = Files.newBufferedReader(c.file, StandardCharsets.UTF_8)) { c.p.load(r); } catch (Exception ignored) {}
		return c;
	}

	public boolean bool(String k, boolean def) { String v = p.getProperty(k); return v == null ? def : "true".equals(v); }
	public int integer(String k, int def) { try { return Integer.parseInt(p.getProperty(k)); } catch (Exception e) { return def; } }
	public double dbl(String k, double def) { try { return Double.parseDouble(p.getProperty(k)); } catch (Exception e) { return def; } }
	public boolean has(String k) { return p.containsKey(k); }

	public void set(String k, Object v) {
		String s = String.valueOf(v);
		if (!s.equals(p.getProperty(k))) { p.setProperty(k, s); dirty = true; }
	}

	public void remove(String k) { if (p.remove(k) != null) dirty = true; }

	public void removePrefix(String prefix) {
		for (Object k : p.keySet().toArray()) if (((String) k).startsWith(prefix)) { p.remove(k); dirty = true; }
	}

	public void save() {
		if (!dirty) return;
		dirty = false;
		try {
			Files.createDirectories(file.getParent());
			try (Writer w = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) { p.store(w, "Multiclient Mod-Menue"); }
		} catch (Exception ignored) {}
	}
}
