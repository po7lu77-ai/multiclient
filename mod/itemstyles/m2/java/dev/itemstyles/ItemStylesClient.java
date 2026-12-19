package dev.itemstyles;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;

/** 26.x */
public class ItemStylesClient implements ClientModInitializer {
	public static KeyMapping OPEN_MENU;

	@Override
	public void onInitializeClient() {
		ItemStyles.bridge = new Platform();
		StyleConfig.load();
		// Ab 26.3 nutzt Minecraft SDL (Taste O = Scancode 18), davor GLFW (Taste O = 79)
		InputConstants.Type type;
		int key;
		try { type = InputConstants.Type.valueOf("KEYBOARD"); key = 18; }
		catch (IllegalArgumentException e) { type = InputConstants.Type.valueOf("KEYSYM"); key = 79; }
		OPEN_MENU = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.itemstyles.open", type, key, KeyMapping.Category.MISC));
		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (OPEN_MENU.consumeClick()) {
				if (client.player != null) Platform.open(client, new StyleScreen());
			}
		});
		ItemStyles.LOGGER.info("[ItemStyles] geladen \u2013 Taste O \u00f6ffnet das Men\u00fc");
	}
}
