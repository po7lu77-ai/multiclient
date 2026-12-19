package dev.itemstyles;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Gemeinsame Konstanten für alle Minecraft-Versionen. */
public final class ItemStyles {
	public static final String MOD_ID = "itemstyles";
	public static final Logger LOGGER = LoggerFactory.getLogger("itemstyles");

	/** Wird pro Minecraft-Version von der Klasse Platform gesetzt. */
	public interface Bridge {
		void runOnClient(Runnable r);
		void activatePack(String packId) throws Exception;
	}

	public static Bridge bridge;

	private ItemStyles() {}
}
