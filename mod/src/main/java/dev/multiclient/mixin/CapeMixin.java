package dev.multiclient.mixin;

import com.mojang.authlib.GameProfile;
import dev.multiclient.Players;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.entity.player.SkinTextures;
import net.minecraft.util.AssetInfo;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.lang.reflect.Method;

/** Gibt Multiclient-Spielern ihre im Launcher angelegte Cape. */
@Mixin(PlayerListEntry.class)
public abstract class CapeMixin {
	@Shadow @Final private GameProfile profile;

	@Inject(method = "getSkinTextures", at = @At("TAIL"), cancellable = true)
	private void multiclient$cape(CallbackInfoReturnable<SkinTextures> cir) {
		Players.Entry e = Players.get(multiclient$name(profile));
		if (e == null || e.cape() == null) return;
		SkinTextures old = cir.getReturnValue();
		if (old == null) return;
		AssetInfo.TextureAsset cape = new AssetInfo.TextureAssetInfo(Identifier.of("multiclient", "cape/" + e.cape()));
		cir.setReturnValue(new SkinTextures(old.body(), cape, old.elytra(), old.model(), old.secure()));
	}

	/** GameProfile hat je nach Version name() oder getName(). */
	private static String multiclient$name(GameProfile p) {
		if (p == null) return null;
		for (String m : new String[] { "name", "getName" }) {
			try {
				Method method = GameProfile.class.getMethod(m);
				return (String) method.invoke(p);
			} catch (Exception ignored) {}
		}
		return null;
	}
}
