package com.boosters.client.mixin;

import com.boosters.BoostersConfig;
import net.minecraft.client.renderer.SkyRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Lets the sun, moon and stars be switched off. */
@Mixin(SkyRenderer.class)
public abstract class SkyDetailMixin {

	@Inject(method = {"renderSun", "renderMoon"}, at = @At("HEAD"), cancellable = true)
	private void boosters$hideSunAndMoon(CallbackInfo ci) {
		BoostersConfig config = BoostersConfig.get();
		if (config.enabled && !config.showSunAndMoon) {
			ci.cancel();
		}
	}

	@Inject(method = "renderStars", at = @At("HEAD"), cancellable = true)
	private void boosters$hideStars(CallbackInfo ci) {
		BoostersConfig config = BoostersConfig.get();
		if (config.enabled && !config.showStars) {
			ci.cancel();
		}
	}
}
