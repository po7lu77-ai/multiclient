package dev.multiclient;

import net.fabricmc.api.ClientModInitializer;

public class MulticlientMod implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		Players.start();
		try {
			dev.multiclient.menu.Platform.init();
		} catch (Throwable t) {
			System.err.println("[Multiclient] Mod-Menü konnte nicht starten: " + t);
		}
	}
}
