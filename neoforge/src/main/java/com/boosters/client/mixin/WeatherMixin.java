package com.boosters.client.mixin;

import com.boosters.BoostersConfig;
import net.minecraft.client.renderer.WeatherEffectRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Lets falling rain and snow be switched off. The sky still darkens and it still sounds like rain. */
@Mixin(WeatherEffectRenderer.class)
public abstract class WeatherMixin {

	@Inject(method = "extractRenderState", at = @At("HEAD"), cancellable = true)
	private void boosters$hideWeather(CallbackInfo ci) {
		BoostersConfig config = BoostersConfig.get();
		if (config.enabled && !config.showWeather) {
			ci.cancel();
		}
	}
}
