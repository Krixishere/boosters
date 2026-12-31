package com.boosters.client.mixin;

import com.boosters.BoostersConfig;
import com.boosters.client.AdaptiveDistance;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/** Skips ground shadows beyond {@link BoostersConfig#entityDetailCullDistance}, the distance nametags disappear at. */
@Mixin(EntityRenderDispatcher.class)
public abstract class EntityShadowCullMixin {

	@Shadow
	public abstract double distanceToSqr(Entity entity);

	@ModifyExpressionValue(method = "render", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/renderer/entity/EntityRenderer;getShadowRadius(Lnet/minecraft/world/entity/Entity;)F"))
	private float boosters$cullDistantShadows(float radius, @Local(argsOnly = true) Entity entity) {
		BoostersConfig config = BoostersConfig.get();
		if (!config.enabled || !config.enableEntityCulling) {
			return radius;
		}
		double cullDist = config.entityDetailCullDistance * AdaptiveDistance.multiplier();
		return distanceToSqr(entity) > cullDist * cullDist ? 0.0F : radius;
	}
}
