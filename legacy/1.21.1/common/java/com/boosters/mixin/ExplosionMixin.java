package com.boosters.mixin;

import com.boosters.BoostersConfig;
import com.boosters.BoostersStats;
import com.boosters.compat.ModCompat;
import com.boosters.util.ExplosionBlockCache;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.HashSet;

/**
 * Speeds up explosions without changing what they do, see {@link ExplosionBlockCache}.
 * Left to Lithium when it's installed, since it optimizes the same code.
 *
 * <p>Vanilla collects the broken blocks in the middle of one long method here: the set it
 * starts with is handed over already filled, and the loops that would fill it run zero times.
 */
@Mixin(Explosion.class)
public abstract class ExplosionMixin {

	@Shadow
	@Final
	private Level level;

	@Shadow
	@Final
	private double x;

	@Shadow
	@Final
	private double y;

	@Shadow
	@Final
	private double z;

	@Shadow
	@Final
	private float radius;

	@Shadow
	@Final
	private ExplosionDamageCalculator damageCalculator;

	@ModifyExpressionValue(method = "explode", at = @At(value = "INVOKE",
			target = "Lcom/google/common/collect/Sets;newHashSet()Ljava/util/HashSet;"))
	private HashSet<BlockPos> boosters$fillFromCache(HashSet<BlockPos> blocks) {
		if (boosters$isActive()) {
			BoostersStats.incrementExplosionsOptimized();
			return boosters$cache().explodedPositions(damageCalculator);
		}
		return blocks;
	}

	@ModifyExpressionValue(method = "explode", at = @At(value = "CONSTANT", args = "intValue=16"))
	private int boosters$skipVanillaRays(int raysPerAxis) {
		return boosters$isActive() ? 0 : raysPerAxis;
	}

	@WrapOperation(method = "explode", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/level/Explosion;getSeenPercent(Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/entity/Entity;)F"))
	private float boosters$seenPercentFromCache(Vec3 center, Entity entity, Operation<Float> original) {
		return boosters$isActive() ? boosters$cache().seenPercent(entity) : original.call(center, entity);
	}

	@Inject(method = "explode", at = @At("RETURN"))
	private void boosters$releaseCache(CallbackInfo ci) {
		ExplosionBlockCache.release();
	}

	@Unique
	private ExplosionBlockCache boosters$cache() {
		return ExplosionBlockCache.of((Explosion) (Object) this, (ServerLevel) level, new Vec3(x, y, z), radius);
	}

	@Unique
	private boolean boosters$isActive() {
		BoostersConfig config = BoostersConfig.get();
		return config.enabled && config.fastExplosions && level instanceof ServerLevel
				&& !ModCompat.shouldDeferExplosions() && ExplosionBlockCache.supports(radius);
	}
}
