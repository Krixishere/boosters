package com.boosters.client.mixin;

import com.boosters.BoostersConfig;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Caps FPS while another window is in front, which vanilla never does in a world. */
@Mixin(Minecraft.class)
public abstract class UnfocusedFpsMixin {

	@Shadow
	public abstract boolean isWindowActive();

	@Inject(method = "getFramerateLimit", at = @At("RETURN"), cancellable = true)
	private void boosters$limitUnfocused(CallbackInfoReturnable<Integer> cir) {
		BoostersConfig config = BoostersConfig.get();
		if (config.enabled && config.limitUnfocusedFps && !isWindowActive()) {
			cir.setReturnValue(Math.min(cir.getReturnValue(), config.unfocusedFps));
		}
	}
}
