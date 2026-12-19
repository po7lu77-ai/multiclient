package dev.multiclient.mixin;

import com.mojang.authlib.GameProfile;
import dev.multiclient.Players;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.util.SkinTextures;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** 1.21.4 – 1.21.8: Gibt Multiclient-Spielern ihre im Launcher angelegte Cape. */
@Mixin(PlayerListEntry.class)
public abstract class CapeMixin {
	@Shadow @Final private GameProfile profile;

	@Inject(method = "getSkinTextures", at = @At("TAIL"), cancellable = true)
	private void multiclient$cape(CallbackInfoReturnable<SkinTextures> cir) {
		Players.Entry e = Players.get(Players.nameOf(profile));
		if (e == null || e.cape() == null) return;
		SkinTextures old = cir.getReturnValue();
		if (old == null) return;
		Identifier cape = Identifier.of("multiclient", "textures/cape/" + e.cape() + ".png");
		cir.setReturnValue(new SkinTextures(old.texture(), old.textureUrl(), cape, old.elytraTexture(), old.model(), old.secure()));
	}
}
