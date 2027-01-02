package dev.multiclient.mixin;

import com.mojang.authlib.GameProfile;
import dev.multiclient.Players;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.core.ClientAsset;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.PlayerSkin;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.lang.reflect.Constructor;
import java.lang.reflect.RecordComponent;

/** 26.x: Gibt Multiclient-Spielern ihre im Launcher angelegte Cape. */
@Mixin(PlayerInfo.class)
public abstract class CapeMixin {
	@Shadow @Final private GameProfile profile;

	@Inject(method = "getSkin", at = @At("TAIL"), cancellable = true)
	private void multiclient$cape(CallbackInfoReturnable<PlayerSkin> cir) {
		Players.Entry e = Players.get(Players.nameOf(profile));
		if (e == null || e.cape() == null) return;
		PlayerSkin old = cir.getReturnValue();
		if (old == null) return;
		ClientAsset.Texture cape = new ClientAsset.ResourceTexture(
				Identifier.fromNamespaceAndPath("multiclient", "cape/" + e.cape()),
				Identifier.fromNamespaceAndPath("multiclient", "textures/cape/" + e.cape() + ".png"));
		try {
			// PlayerSkin ist ein Record: alle Teile übernehmen, nur die Cape (2. Teil) ersetzen
			RecordComponent[] parts = PlayerSkin.class.getRecordComponents();
			Object[] args = new Object[parts.length];
			Class<?>[] types = new Class<?>[parts.length];
			for (int i = 0; i < parts.length; i++) {
				types[i] = parts[i].getType();
				args[i] = parts[i].getAccessor().invoke(old);
			}
			for (int i = 0; i < parts.length; i++) {
				if (parts[i].getName().equals("cape") || (i == 1 && !hasCape(parts))) { args[i] = cape; break; }
			}
			Constructor<PlayerSkin> c = PlayerSkin.class.getDeclaredConstructor(types);
			c.setAccessible(true);
			cir.setReturnValue(c.newInstance(args));
		} catch (Exception ignored) {}
	}

	private static boolean hasCape(RecordComponent[] parts) {
		for (RecordComponent p : parts) if (p.getName().equals("cape")) return true;
		return false;
	}
}
