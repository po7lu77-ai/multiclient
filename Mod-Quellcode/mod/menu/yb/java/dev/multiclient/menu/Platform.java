package dev.multiclient.menu;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.option.SimpleOption;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

import java.lang.reflect.Field;
import java.nio.file.Path;

/** Minecraft 1.21.9 – 1.21.11 (Yarn). */
public final class Platform implements Game {
	public static KeyBinding MENU, ZOOM;
	private static Field VALUE;
	private static final KeyBinding.Category CATEGORY = KeyBinding.Category.create(Identifier.of("multiclient", "main"));

	public static void init() {
		Core.init(new Platform());
		MENU = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.multiclient.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, CATEGORY));
		ZOOM = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.multiclient.zoom", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_C, CATEGORY));
		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (MENU.wasPressed()) {
				if (client.player != null && client.currentScreen == null) client.setScreen(new MenuScreen());
			}
			Core.tick();
		});
	}

	/** Vom HudMixin aufgerufen. */
	public static void drawHud(DrawContext ctx) {
		MinecraftClient c = MinecraftClient.getInstance();
		if (c.player == null || c.options.hudHidden) return;
		Core.drawHud(canvas(ctx, c.textRenderer), c.getWindow().getScaledWidth(), c.getWindow().getScaledHeight());
	}

	static Canvas canvas(DrawContext ctx, TextRenderer tr) {
		return new Canvas() {
			public void fill(int x1, int y1, int x2, int y2, int color) { ctx.fill(x1, y1, x2, y2, color); }
			public void text(String s, int x, int y, int color) { ctx.drawTextWithShadow(tr, s, x, y, color); }
			public int width(String s) { return tr.getWidth(s); }
		};
	}

	private static MinecraftClient mc() { return MinecraftClient.getInstance(); }

	@Override public Path gameDir() { return FabricLoader.getInstance().getGameDir(); }
	@Override public boolean inWorld() { return mc().player != null; }

	@Override public String playerName() {
		ClientPlayerEntity p = mc().player;
		return p == null ? null : p.getName().getString();
	}

	@Override public int fps() { return mc().getCurrentFps(); }

	@Override public double[] pos() {
		ClientPlayerEntity p = mc().player;
		return p == null ? null : new double[] { p.getX(), p.getY(), p.getZ() };
	}

	@Override public float yaw() { ClientPlayerEntity p = mc().player; return p == null ? 0 : p.getYaw(); }

	@Override public int ping() {
		MinecraftClient c = mc();
		ClientPlayNetworkHandler h = c.getNetworkHandler();
		if (h == null || c.player == null) return -1;
		PlayerListEntry e = h.getPlayerListEntry(c.player.getUuid());
		return e == null ? -1 : e.getLatency();
	}

	private static KeyBinding key(Key k) {
		GameOptions o = mc().options;
		return switch (k) {
			case FORWARD -> o.forwardKey;
			case LEFT -> o.leftKey;
			case BACK -> o.backKey;
			case RIGHT -> o.rightKey;
			case JUMP -> o.jumpKey;
			case SNEAK -> o.sneakKey;
			case ATTACK -> o.attackKey;
			case USE -> o.useKey;
		};
	}

	@Override public boolean down(Key k) { return key(k).isPressed(); }
	@Override public boolean zoomKeyDown() { return ZOOM != null && ZOOM.isPressed(); }

	@Override public void holdSprint() {
		KeyBinding s = mc().options.sprintKey;
		if (!s.isPressed()) s.setPressed(true);
	}

	@Override public void releaseSprint() { mc().options.sprintKey.setPressed(false); }

	private static SimpleOption<?> opt(Opt o) {
		GameOptions g = mc().options;
		return switch (o) {
			case GAMMA -> g.getGamma();
			case FOV -> g.getFov();
			case SENSITIVITY -> g.getMouseSensitivity();
		};
	}

	@Override public Object option(Opt o) { return opt(o).getValue(); }

	@Override public void forceOption(Opt o, Object value) {
		try {
			if (VALUE == null) {
				for (String n : new String[] { "value", "field_37868" }) {
					try { VALUE = SimpleOption.class.getDeclaredField(n); VALUE.setAccessible(true); break; } catch (NoSuchFieldException ignored) {}
				}
			}
			if (VALUE != null) VALUE.set(opt(o), value);
		} catch (Exception ignored) {}
	}

	@Override public boolean smoothCamera() { return mc().options.smoothCameraEnabled; }
	@Override public void smoothCamera(boolean on) { mc().options.smoothCameraEnabled = on; }
	@Override public boolean itemStylesInstalled() { return FabricLoader.getInstance().isModLoaded("itemstyles"); }

	@Override public void openItemStyles() {
		try {
			Object s = Class.forName("dev.itemstyles.StyleScreen").getDeclaredConstructor().newInstance();
			mc().setScreen((Screen) s);
		} catch (Throwable ignored) {}
	}
}
