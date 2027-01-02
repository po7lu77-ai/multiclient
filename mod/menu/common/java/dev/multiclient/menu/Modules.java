package dev.multiclient.menu;

import dev.multiclient.menu.Game.Key;
import dev.multiclient.menu.Game.Opt;

import java.util.ArrayDeque;
import java.util.List;

/** Alle eigenen Mods und was sie jeden Tick tun. */
public final class Modules {
	public static final Module AUTOSPRINT = new Module("autosprint", Module.Cat.GAME, false, false, false);
	public static final Module FULLBRIGHT = new Module("fullbright", Module.Cat.GAME, false, false, false);
	public static final Module ZOOM = new Module("zoom", Module.Cat.GAME, false, false, true,
			Setting.num("strength", 2, 10, 4), Setting.bool("cinematic", true), Setting.bool("slowmouse", true));
	public static final Module FPS = new Module("fps", Module.Cat.HUD, false, false, false);
	public static final Module CPS = new Module("cps", Module.Cat.HUD, false, false, false, Setting.bool("right", false));
	public static final Module PING = new Module("ping", Module.Cat.HUD, false, false, false);
	public static final Module COORDS = new Module("coords", Module.Cat.HUD, false, false, false, Setting.bool("facing", true));
	public static final Module SPEED = new Module("speed", Module.Cat.HUD, false, false, false);
	public static final Module CLOCK = new Module("clock", Module.Cat.HUD, false, false, false, Setting.bool("h24", true));
	public static final Module KEYSTROKES = new Module("keystrokes", Module.Cat.HUD, false, false, false,
			Setting.bool("mouse", true), Setting.bool("space", true));
	public static final Module ITEMSTYLES = new Module("itemstyles", Module.Cat.PLUS, true, true, false);
	public static final Module RAINBOW = new Module("rainbow", Module.Cat.PLUS, true, false, false, Setting.num("speed", 1, 5, 2));

	public static final List<Module> ALL = List.of(AUTOSPRINT, FULLBRIGHT, ZOOM, FPS, CPS, PING, COORDS, SPEED, CLOCK, KEYSTROKES, ITEMSTYLES, RAINBOW);

	private Modules() {}

	// ------------------------------------------------------------ Zustand
	private static boolean sprinting;
	private static boolean zooming;
	private static Object zoomFov, zoomSens;
	private static boolean zoomSmooth;
	private static final ArrayDeque<Long> leftClicks = new ArrayDeque<>(), rightClicks = new ArrayDeque<>();
	private static boolean lastLeft, lastRight;
	private static double[] lastPos;
	private static double speed;

	public static void tick() {
		Game g = Core.game;
		if (!g.inWorld()) { stopZoom(); lastPos = null; return; }
		autoSprint(g);
		fullbright(g);
		zoom(g);
		sampleClicks();
		double[] p = g.pos();
		if (p != null && lastPos != null) {
			double d = Math.hypot(p[0] - lastPos[0], p[2] - lastPos[2]) * 20;
			speed = speed * 0.6 + d * 0.4;
			if (speed < 0.01) speed = 0;
		}
		lastPos = p;
	}

	private static void autoSprint(Game g) {
		if (AUTOSPRINT.on()) {
			if (g.down(Key.FORWARD) && !g.down(Key.SNEAK)) { g.holdSprint(); sprinting = true; }
			else if (sprinting) { g.releaseSprint(); sprinting = false; }
		} else if (sprinting) { g.releaseSprint(); sprinting = false; }
	}

	private static void fullbright(Game g) {
		Config c = Core.cfg;
		boolean active = c.bool("fb.active", false);
		if (FULLBRIGHT.on()) {
			Object cur = g.option(Opt.GAMMA);
			double now = cur instanceof Number n ? n.doubleValue() : 0.5;
			if (!active) { c.set("fb.orig", now > 1 ? 0.5 : now); c.set("fb.active", true); c.save(); }
			if (now < 15) g.forceOption(Opt.GAMMA, 15.0);
		} else if (active) {
			g.forceOption(Opt.GAMMA, Math.max(0, Math.min(1, c.dbl("fb.orig", 0.5))));
			c.set("fb.active", false); c.save();
		}
	}

	private static void zoom(Game g) {
		boolean want = ZOOM.on() && g.zoomKeyDown();
		if (want && !zooming) {
			zoomFov = g.option(Opt.FOV);
			zoomSens = g.option(Opt.SENSITIVITY);
			zoomSmooth = g.smoothCamera();
			int fov = zoomFov instanceof Number n ? n.intValue() : 70;
			g.forceOption(Opt.FOV, Math.max(1, Math.round(fov / (float) ZOOM.get("strength"))));
			if (ZOOM.is("slowmouse") && zoomSens instanceof Number n) g.forceOption(Opt.SENSITIVITY, n.doubleValue() * 0.4);
			if (ZOOM.is("cinematic")) g.smoothCamera(true);
			zooming = true;
		} else if (!want) stopZoom();
	}

	private static void stopZoom() {
		if (!zooming) return;
		Game g = Core.game;
		if (zoomFov != null) g.forceOption(Opt.FOV, zoomFov);
		if (zoomSens != null) g.forceOption(Opt.SENSITIVITY, zoomSens);
		g.smoothCamera(zoomSmooth);
		zooming = false;
	}

	/** Wird jeden Tick und jedes Bild aufgerufen, damit schnelle Klicks mitgezählt werden. */
	public static void sampleClicks() {
		Game g = Core.game;
		long now = System.currentTimeMillis();
		boolean l = g.down(Key.ATTACK), r = g.down(Key.USE);
		if (l && !lastLeft) leftClicks.add(now);
		if (r && !lastRight) rightClicks.add(now);
		lastLeft = l; lastRight = r;
		while (!leftClicks.isEmpty() && now - leftClicks.peekFirst() > 1000) leftClicks.pollFirst();
		while (!rightClicks.isEmpty() && now - rightClicks.peekFirst() > 1000) rightClicks.pollFirst();
	}

	public static int leftCps() { return leftClicks.size(); }
	public static int rightCps() { return rightClicks.size(); }
	public static double speed() { return speed; }

	/** Beim Schließen des Spiels: Einstellungen wieder normal machen. */
	public static void shutdown() { stopZoom(); }
}
