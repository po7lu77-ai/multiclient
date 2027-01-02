package dev.multiclient.menu;

import java.nio.file.Path;

/** Alles, was die Mods vom Spiel brauchen. Jede Minecraft-Version liefert ihre eigene Umsetzung. */
public interface Game {
	enum Key { FORWARD, LEFT, BACK, RIGHT, JUMP, SNEAK, ATTACK, USE }
	enum Opt { GAMMA, FOV, SENSITIVITY }

	Path gameDir();
	boolean inWorld();
	/** Name des eigenen Spielers, oder null. */
	String playerName();
	int fps();
	/** x, y, z des Spielers oder null. */
	double[] pos();
	float yaw();
	/** Ping in ms, -1 wenn unbekannt. */
	int ping();
	boolean down(Key k);
	boolean zoomKeyDown();
	/** Sprint-Taste gedrückt halten (nur wenn sie nicht schon gedrückt ist). */
	void holdSprint();
	void releaseSprint();
	/** Wert einer Einstellung (Double oder Integer). */
	Object option(Opt o);
	/** Einstellung ohne Prüfung setzen (z. B. Helligkeit über 100 %). */
	void forceOption(Opt o, Object value);
	boolean smoothCamera();
	void smoothCamera(boolean on);
	boolean itemStylesInstalled();
	void openItemStyles();
}
