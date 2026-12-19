package dev.multiclient.mixin;

import dev.multiclient.Players;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** 26.x: Setzt das Multiclient-Zeichen vor den Spielernamen. */
@Mixin(Player.class)
public abstract class NameTagMixin {
	@Inject(method = "getDisplayName", at = @At("RETURN"), cancellable = true)
	private void multiclient$badge(CallbackInfoReturnable<Component> cir) {
		Component name = cir.getReturnValue();
		if (name == null) return;
		Players.Entry e = Players.get(((Player) (Object) this).getName().getString());
		if (e == null) return;
		MutableComponent badge = Component.literal("plus".equals(e.badge()) ? "\uEC1B " : "\uEC1A ").withStyle(ChatFormatting.WHITE);
		cir.setReturnValue(badge.append(name));
	}
}
