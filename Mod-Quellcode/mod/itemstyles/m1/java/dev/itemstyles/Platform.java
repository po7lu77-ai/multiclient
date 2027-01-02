package dev.itemstyles;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.server.packs.repository.PackRepository;

/** Minecraft-Aufrufe für 26.x. */
public final class Platform implements ItemStyles.Bridge {
	@Override
	public void runOnClient(Runnable r) {
		Minecraft.getInstance().execute(r);
	}

	@Override
	public void activatePack(String packId) {
		Minecraft mc = Minecraft.getInstance();
		PackRepository repo = mc.getResourcePackRepository();
		repo.reload();
		if (!repo.getSelectedIds().contains(packId)) repo.addPack(packId);
		if (!mc.options.resourcePacks.contains(packId)) {
			mc.options.resourcePacks.add(packId);
			mc.options.save();
		}
		mc.reloadResourcePacks();
	}

	/** Bildschirm öffnen: ab 26.2 über mc.gui, davor direkt über Minecraft. */
	public static void open(Minecraft mc, Screen screen) {
		try {
			Object gui = Minecraft.class.getField("gui").get(mc);
			gui.getClass().getMethod("setScreen", Screen.class).invoke(gui, screen);
			return;
		} catch (Exception ignored) {}
		try {
			Minecraft.class.getMethod("setScreen", Screen.class).invoke(mc, screen);
		} catch (Exception e) {
			ItemStyles.LOGGER.error("[ItemStyles] Menü konnte nicht geöffnet werden", e);
		}
	}
}
