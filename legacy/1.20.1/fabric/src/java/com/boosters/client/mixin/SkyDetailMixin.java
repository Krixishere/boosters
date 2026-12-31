package com.boosters.client.mixin;

import com.boosters.BoostersConfig;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.BufferBuilder;
import net.minecraft.client.renderer.LevelRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/** Lets the sun, moon and stars be switched off. The first of the three draws in renderSky is the sunrise glow. */
@Mixin(LevelRenderer.class)
public abstract class SkyDetailMixin {

	@WrapOperation(method = "renderSky", at = @At(value = "INVOKE", ordinal = 1, target = "Lcom/mojang/blaze3d/vertex/BufferUploader;drawWithShader(Lcom/mojang/blaze3d/vertex/BufferBuilder$RenderedBuffer;)V"))
	private void boosters$hideSun(BufferBuilder.RenderedBuffer mesh, Operation<Void> original) {
		boosters$drawUnlessHidden(mesh, original);
	}

	@WrapOperation(method = "renderSky", at = @At(value = "INVOKE", ordinal = 2, target = "Lcom/mojang/blaze3d/vertex/BufferUploader;drawWithShader(Lcom/mojang/blaze3d/vertex/BufferBuilder$RenderedBuffer;)V"))
	private void boosters$hideMoon(BufferBuilder.RenderedBuffer mesh, Operation<Void> original) {
		boosters$drawUnlessHidden(mesh, original);
	}

	@Unique
	private static void boosters$drawUnlessHidden(BufferBuilder.RenderedBuffer mesh, Operation<Void> original) {
		BoostersConfig config = BoostersConfig.get();
		if (config.enabled && !config.showSunAndMoon) {
			mesh.release();
		} else {
			original.call(mesh);
		}
	}

	@ModifyExpressionValue(method = "renderSky", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/multiplayer/ClientLevel;getStarBrightness(F)F"))
	private float boosters$hideStars(float brightness) {
		BoostersConfig config = BoostersConfig.get();
		return config.enabled && !config.showStars ? 0.0F : brightness;
	}
}
