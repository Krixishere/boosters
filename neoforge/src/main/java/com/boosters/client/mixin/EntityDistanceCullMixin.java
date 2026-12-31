package com.boosters.client.mixin;

import com.boosters.BoostersConfig;
import com.boosters.BoostersStats;
import com.boosters.client.AdaptiveDistance;
import com.boosters.client.MobLimit;
import com.boosters.compat.ModCompat;
import com.boosters.util.EntityTypeFilter;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Adds a hard distance cutoff on top of vanilla's frustum-only check, so entities
 * far beyond normal interaction range are never submitted for rendering at all.
 * No-ops when a dedicated entity-culling mod is present (see ModCompat) to avoid
 * two mods fighting over the same shouldRender() decision.
 */
@Mixin(EntityRenderDispatcher.class)
public abstract class EntityDistanceCullMixin {

	@Unique
	private static final EntityTypeFilter boosters$excluded = new EntityTypeFilter();

	@Inject(method = "shouldRender", at = @At("HEAD"), cancellable = true)
	private void boosters$cullDistantEntities(Entity entity, Frustum culler, double camX, double camY, double camZ,
			float partialTicks, CallbackInfoReturnable<Boolean> cir) {
		BoostersConfig config = BoostersConfig.get();
		if (!config.enabled || !config.enableEntityCulling || ModCompat.shouldDeferEntityCulling()) {
			return;
		}

		double maxDistance = config.entityCullingMaxDistance * AdaptiveDistance.multiplier();
		if (entity.distanceToSqr(camX, camY, camZ) > maxDistance * maxDistance
				&& !boosters$mustStayVisible(entity, config)) {
			BoostersStats.incrementEntitiesCulled();
			cir.setReturnValue(false);
		}
	}

	@Inject(method = "shouldRender", at = @At("RETURN"), cancellable = true)
	private void boosters$limitMobs(Entity entity, Frustum culler, double camX, double camY, double camZ,
			float partialTicks, CallbackInfoReturnable<Boolean> cir) {
		BoostersConfig config = BoostersConfig.get();
		if (!cir.getReturnValue() || !config.enabled || !config.limitVisibleMobs || !(entity instanceof Mob)
				|| boosters$mustStayVisible(entity, config)
				|| MobLimit.allows(entity.getId(), entity.distanceToSqr(camX, camY, camZ))) {
			return;
		}
		BoostersStats.incrementEntitiesCulled();
		cir.setReturnValue(false);
	}

	/** Glowing entities are meant to be seen from afar, and a vehicle shouldn't vanish from under a visible player. */
	@Unique
	private static boolean boosters$mustStayVisible(Entity entity, BoostersConfig config) {
		return boosters$excluded.matches(entity, config.entityCullingExcludeTypes)
				|| entity.isCurrentlyGlowing()
				|| entity.isVehicle() && entity.hasPassenger(passenger -> passenger instanceof Player);
	}
}
