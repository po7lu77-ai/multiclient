package dev.itemstyles;

import net.minecraft.client.MinecraftClient;
import net.minecraft.resource.ResourcePackManager;

/** Minecraft-Aufrufe für 1.21.4 – 1.21.11. */
public final class Platform implements ItemStyles.Bridge {
	@Override
	public void runOnClient(Runnable r) {
		MinecraftClient.getInstance().execute(r);
	}

	@Override
	public void activatePack(String packId) {
		MinecraftClient mc = MinecraftClient.getInstance();
		ResourcePackManager repo = mc.getResourcePackManager();
		repo.scanPacks();
		if (!repo.getEnabledIds().contains(packId)) repo.enable(packId);
		if (!mc.options.resourcePacks.contains(packId)) {
			mc.options.resourcePacks.add(packId);
			mc.options.write();
		}
		mc.reloadResources();
	}
}
