package com.boosters.mixin;

import com.boosters.BoostersConfig;
import com.boosters.compat.ModCompat;
import com.boosters.util.ExplosionBlockCache;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** The damage calculation works out how exposed an entity is a second time, see {@link ExplosionMixin}. */
@Mixin(ExplosionDamageCalculator.class)
public abstract class ExplosionDamageMixin {

	@WrapOperation(method = "getEntityDamageAmount", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/level/Explosion;getSeenPercent(Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/entity/Entity;)F"))
	private float boosters$seenPercentFromCache(Vec3 center, Entity entity, Operation<Float> original,
			@Local(argsOnly = true) Explosion explosion) {
		BoostersConfig config = BoostersConfig.get();
		if (config.enabled && config.fastExplosions && entity.level() instanceof ServerLevel level
				&& !ModCompat.shouldDeferExplosions() && ExplosionBlockCache.supports(explosion.radius())) {
			return ExplosionBlockCache.of(explosion, level, center, explosion.radius()).seenPercent(entity);
		}
		return original.call(center, entity);
	}
}
