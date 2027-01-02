package dev.multiclient.menu;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;

import java.nio.file.Path;

/** Minecraft 26.1 – 26.3. */
public final class Platform implements Game {
	public static KeyMapping MENU, ZOOM;

	public static void init() {
		Core.init(new Platform());
		// Ab 26.3 nutzt Minecraft SDL (Scancodes), davor GLFW
		InputConstants.Type type;
		int menuKey, zoomKey;
		try { type = InputConstants.Type.valueOf("KEYBOARD"); menuKey = 229; zoomKey = 6; }
		catch (IllegalArgumentException e) { type = InputConstants.Type.valueOf("KEYSYM"); menuKey = 344; zoomKey = 67; }
		MENU = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.multiclient.menu", type, menuKey, KeyMapping.Category.MISC));
		ZOOM = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.multiclient.zoom", type, zoomKey, KeyMapping.Category.MISC));
		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (MENU.consumeClick()) {
				if (client.player != null) open(client, new MenuScreen());
			}
			Core.tick();
		});
		HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("multiclient", "hud"), (graphics, delta) -> drawHud(graphics));
	}

	static void drawHud(GuiGraphicsExtractor g) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null || Boolean.TRUE.equals(R.get(mc.options, "hideGui"))) return;
		Core.drawHud(canvas(g, mc.font), g.guiWidth(), g.guiHeight());
	}

	static Canvas canvas(GuiGraphicsExtractor g, Font font) {
		return new Canvas() {
			public void fill(int x1, int y1, int x2, int y2, int color) { g.fill(x1, y1, x2, y2, color); }
			public void text(String s, int x, int y, int color) { g.text(font, Component.literal(s).getVisualOrderText(), x, y, color, true); }
			public int width(String s) { return font.width(s); }
		};
	}

	/** Bildschirm öffnen: ab 26.2 über mc.gui, davor direkt über Minecraft. */
	static void open(Minecraft mc, Screen screen) {
		try {
			Object gui = Minecraft.class.getField("gui").get(mc);
			gui.getClass().getMethod("setScreen", Screen.class).invoke(gui, screen);
			return;
		} catch (Exception ignored) {}
		try { Minecraft.class.getMethod("setScreen", Screen.class).invoke(mc, screen); } catch (Exception ignored) {}
	}

	private static Minecraft mc() { return Minecraft.getInstance(); }

	@Override public Path gameDir() { return FabricLoader.getInstance().getGameDir(); }
	@Override public boolean inWorld() { return mc().player != null; }

	@Override public String playerName() {
		Player p = mc().player;
		return p == null ? null : p.getName().getString();
	}

	@Override public int fps() { return R.call(mc(), "getFps") instanceof Integer i ? i : 0; }

	@Override public double[] pos() {
		Player p = mc().player;
		Object v = R.call(p, "position");
		if (!(R.get(v, "x") instanceof Double x) || !(R.get(v, "y") instanceof Double y) || !(R.get(v, "z") instanceof Double z)) return null;
		return new double[] { x, y, z };
	}

	@Override public float yaw() { return R.call(mc().player, "getYRot") instanceof Float f ? f : 0f; }

	@Override public int ping() {
		Minecraft c = mc();
		if (c.player == null) return -1;
		Object conn = R.call(c, "getConnection");
		Object info = R.call(conn, "getPlayerInfo", R.call(c.player, "getUUID"));
		return R.call(info, "getLatency") instanceof Integer i ? i : -1;
	}

	private static KeyMapping key(String name) { return R.get(mc().options, name) instanceof KeyMapping k ? k : null; }

	private static String keyName(Key k) {
		return switch (k) {
			case FORWARD -> "keyUp";
			case LEFT -> "keyLeft";
			case BACK -> "keyDown";
			case RIGHT -> "keyRight";
			case JUMP -> "keyJump";
			case SNEAK -> "keyShift";
			case ATTACK -> "keyAttack";
			case USE -> "keyUse";
		};
	}

	@Override public boolean down(Key k) { KeyMapping m = key(keyName(k)); return m != null && m.isDown(); }
	@Override public boolean zoomKeyDown() { return ZOOM != null && ZOOM.isDown(); }

	@Override public void holdSprint() {
		KeyMapping s = key("keySprint");
		if (s != null && !s.isDown()) R.call(s, "setDown", true);
	}

	@Override public void releaseSprint() { R.call(key("keySprint"), "setDown", false); }

	private static Object opt(Opt o) {
		return R.call(mc().options, switch (o) { case GAMMA -> "gamma"; case FOV -> "fov"; case SENSITIVITY -> "sensitivity"; });
	}

	@Override public Object option(Opt o) { return R.call(opt(o), "get"); }
	@Override public void forceOption(Opt o, Object value) { R.set(opt(o), "value", value); }
	@Override public boolean smoothCamera() { return Boolean.TRUE.equals(R.get(mc().options, "smoothCamera")); }
	@Override public void smoothCamera(boolean on) { R.set(mc().options, "smoothCamera", on); }
	@Override public boolean itemStylesInstalled() { return FabricLoader.getInstance().isModLoaded("itemstyles"); }

	@Override public void openItemStyles() {
		try { open(mc(), (Screen) Class.forName("dev.itemstyles.StyleScreen").getDeclaredConstructor().newInstance()); } catch (Throwable ignored) {}
	}
}
