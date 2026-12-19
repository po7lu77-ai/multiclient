package dev.itemstyles;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

/** 1.21.9 – 1.21.11 */
public class ItemStylesClient implements ClientModInitializer {
	public static KeyBinding OPEN_MENU;

	@Override
	public void onInitializeClient() {
		ItemStyles.bridge = new Platform();
		StyleConfig.load();
		OPEN_MENU = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.itemstyles.open", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_O, KeyBinding.Category.create(Identifier.of("itemstyles", "main"))));
		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (OPEN_MENU.wasPressed()) {
				if (client.player != null) client.setScreen(new StyleScreen());
			}
		});
		ItemStyles.LOGGER.info("[ItemStyles] geladen \u2013 Taste O \u00f6ffnet das Men\u00fc");
	}
}
