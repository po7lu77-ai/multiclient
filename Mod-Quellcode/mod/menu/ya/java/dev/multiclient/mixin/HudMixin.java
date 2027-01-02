package dev.multiclient.mixin;

import dev.multiclient.menu.Platform;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 1.21.x: Zeichnet die HUD-Anzeigen des Mod-Menüs über das normale HUD. */
@Mixin(InGameHud.class)
public abstract class HudMixin {
	@Inject(method = "render", at = @At("TAIL"))
	private void multiclient$hud(DrawContext context, RenderTickCounter tickCounter, CallbackInfo ci) {
		Platform.drawHud(context);
	}
}
