package dev.multiclient.mixin;

import dev.multiclient.Players;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Setzt das Multiclient-Zeichen vor den Namen über dem Kopf. */
@Mixin(EntityRenderer.class)
public abstract class NameTagMixin {
	@Inject(method = "getDisplayName", at = @At("RETURN"), cancellable = true)
	private void multiclient$badge(Entity entity, CallbackInfoReturnable<Text> cir) {
		Text name = cir.getReturnValue();
		if (name == null || !(entity instanceof PlayerEntity)) return;
		Players.Entry e = Players.get(entity.getName().getString());
		if (e == null) return;
		// \uEC1A = Multiclient-Zeichen, \uEC1B = goldenes Multi+-Zeichen (Bilder in assets/minecraft/font)
		MutableText badge = Text.literal("plus".equals(e.badge()) ? "\uEC1B " : "\uEC1A ").formatted(Formatting.WHITE);
		cir.setReturnValue(badge.append(name));
	}
}
