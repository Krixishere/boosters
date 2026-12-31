package com.boosters.client.mixin;

import com.boosters.BoostersConfig;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.util.Mth;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Lets the haze at the edge of the render distance be switched off. Fog that is part of the
 * game (water, lava, blindness, the Nether) stays, so this gives no unfair view: only the
 * range vanilla uses for plain distance fog is recognized.
 */
@Mixin(FogRenderer.class)
public abstract class FogMixin {

	@Inject(method = "setupFog", at = @At("TAIL"))
	private static void boosters$removeDistanceFog(Camera camera, FogRenderer.FogMode mode, float renderDistance,
			boolean thickFog, float partialTick, CallbackInfo ci) {
		BoostersConfig config = BoostersConfig.get();
		if (!config.enabled || config.showDistanceFog || thickFog || mode != FogRenderer.FogMode.FOG_TERRAIN) {
			return;
		}
		float distanceFogStart = renderDistance - Mth.clamp(renderDistance / 10.0F, 4.0F, 64.0F);
		if (RenderSystem.getShaderFogStart() == distanceFogStart && RenderSystem.getShaderFogEnd() == renderDistance) {
			RenderSystem.setShaderFogStart(Float.MAX_VALUE / 2.0F);
			RenderSystem.setShaderFogEnd(Float.MAX_VALUE);
		}
	}
}
