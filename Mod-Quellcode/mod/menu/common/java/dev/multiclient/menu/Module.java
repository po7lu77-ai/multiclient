package dev.multiclient.menu;

import java.util.List;

/** Eine Mod im Menü. */
public final class Module {
	public enum Cat { HUD, GAME, PLUS }

	public final String id;
	public final Cat cat;
	public final boolean plus;
	/** true: keine An/Aus-Mod, sondern ein Knopf (z. B. Item Styles öffnen). */
	public final boolean action;
	final boolean defOn;
	public final List<Setting> settings;

	Module(String id, Cat cat, boolean plus, boolean action, boolean defOn, Setting... settings) {
		this.id = id; this.cat = cat; this.plus = plus; this.action = action; this.defOn = defOn; this.settings = List.of(settings);
	}

	public String name() { return L.t("mod." + id); }
	public String desc() { return L.t("desc." + id); }
	public boolean locked() { return plus && !Core.isPlus(); }
	/** Eingeschaltet (und erlaubt). */
	public boolean on() { return !action && !locked() && Core.cfg.bool("m." + id, defOn); }
	public boolean rawOn() { return Core.cfg.bool("m." + id, defOn); }
	public void set(boolean v) { Core.cfg.set("m." + id, v); }

	public int get(String setting) {
		for (Setting s : settings) if (s.id().equals(setting)) return Core.cfg.integer("m." + id + "." + setting, s.def());
		return 0;
	}

	public boolean is(String setting) { return get(setting) != 0; }
	public void put(String setting, int v) { Core.cfg.set("m." + id + "." + setting, v); }
	public boolean hud() { return cat == Cat.HUD; }
}
