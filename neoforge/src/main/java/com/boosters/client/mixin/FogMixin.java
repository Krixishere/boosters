package com.boosters.client.mixin;

import com.boosters.BoostersConfig;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.renderer.fog.FogRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Lets the haze at the edge of the render distance be switched off. Fog that is part of the
 * game (water, lava, blindness, the Nether) stays, so this gives no unfair view.
 */
@Mixin(FogRenderer.class)
public abstract class FogMixin {

	@Inject(method = "setupFog", at = @At("RETURN"))
	private void boosters$removeDistanceFog(CallbackInfoReturnable<FogData> cir) {
		BoostersConfig config = BoostersConfig.get();
		if (config.enabled && !config.showDistanceFog) {
			FogData fog = cir.getReturnValue();
			fog.renderDistanceStart = Float.MAX_VALUE / 2.0F;
			fog.renderDistanceEnd = Float.MAX_VALUE;
		}
	}
}
