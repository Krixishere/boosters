package com.boosters.client.mixin;

import com.boosters.BoostersConfig;
import com.boosters.client.AdaptiveDistance;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Tightens the distance at which nameplates are shown, independent of the entity's own
 * render-distance cutoff (EntityDistanceCullMixin). Most renderers replace shouldShowName
 * without calling the original, so its only caller is hooked instead.
 */
@Mixin(EntityRenderer.class)
public abstract class EntityNameTagCullMixin {

	@Shadow
	@Final
	protected EntityRenderDispatcher entityRenderDispatcher;

	@WrapOperation(method = "render", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/renderer/entity/EntityRenderer;shouldShowName(Lnet/minecraft/world/entity/Entity;)Z"))
	private boolean boosters$cullDistantNameTags(EntityRenderer<?> renderer, Entity entity, Operation<Boolean> original) {
		BoostersConfig config = BoostersConfig.get();
		if (config.enabled && config.enableEntityCulling) {
			double cullDist = config.entityDetailCullDistance * AdaptiveDistance.multiplier();
			if (entityRenderDispatcher.distanceToSqr(entity) > cullDist * cullDist) {
				return false;
			}
		}
		return original.call(renderer, entity);
	}
}
