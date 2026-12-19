package dev.multiclient;

import net.fabricmc.api.ClientModInitializer;

public class MulticlientMod implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		Players.start();
	}
}
