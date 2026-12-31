package com.boosters.client.mixin;

import com.boosters.BoostersConfig;
import com.boosters.BoostersStats;
import com.boosters.client.OcclusionCulling;
import com.boosters.util.EntityTypeFilter;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Treats an entity behind solid blocks like one outside the view. Hooking the box check itself
 * keeps vanilla's exceptions working: leashes, guardian beams and entities that are never culled.
 */
@Mixin(EntityRenderer.class)
public abstract class EntityOcclusionMixin {

	@Unique
	private static final EntityTypeFilter boosters$excluded = new EntityTypeFilter();

	@WrapOperation(method = "shouldRender", at = @At(value = "INVOKE", ordinal = 0,
			target = "Lnet/minecraft/client/renderer/culling/Frustum;isVisible(Lnet/minecraft/world/phys/AABB;)Z"))
	private boolean boosters$hideBehindBlocks(Frustum culler, AABB box, Operation<Boolean> original,
			@Local(argsOnly = true) Entity entity) {
		if (!original.call(culler, box)) {
			return false;
		}
		BoostersConfig config = BoostersConfig.get();
		if (!OcclusionCulling.isActive(config) || boosters$showsThroughWalls(entity)
				|| boosters$excluded.matches(entity, config.entityCullingExcludeTypes)
				|| !OcclusionCulling.isEntityHidden(entity.getId(), box)) {
			return true;
		}
		BoostersStats.incrementHiddenBehindBlocks();
		return false;
	}

	/** Name tags and glowing outlines are drawn through walls. */
	@Unique
	private static boolean boosters$showsThroughWalls(Entity entity) {
		return entity instanceof Player || entity.isCustomNameVisible()
				|| Minecraft.getInstance().shouldEntityAppearGlowing(entity);
	}
}
