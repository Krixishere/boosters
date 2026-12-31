package com.boosters.client.mixin;

import com.boosters.BoostersConfig;
import com.mojang.blaze3d.platform.FramerateLimitTracker;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Caps FPS while another window is in front. Vanilla only does this when minimized or idle. */
@Mixin(FramerateLimitTracker.class)
public abstract class UnfocusedFpsMixin {

	@Shadow
	@Final
	private Minecraft minecraft;

	@Inject(method = "getFramerateLimit", at = @At("RETURN"), cancellable = true)
	private void boosters$limitUnfocused(CallbackInfoReturnable<Integer> cir) {
		BoostersConfig config = BoostersConfig.get();
		if (config.enabled && config.limitUnfocusedFps && !minecraft.isWindowActive()) {
			cir.setReturnValue(Math.min(cir.getReturnValue(), config.unfocusedFps));
		}
	}
}
