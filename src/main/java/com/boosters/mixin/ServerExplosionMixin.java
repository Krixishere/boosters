package com.boosters.mixin;

import com.boosters.BoostersConfig;
import com.boosters.BoostersStats;
import com.boosters.compat.ModCompat;
import com.boosters.util.ExplosionBlockCache;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.level.ServerExplosion;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;

/**
 * Speeds up explosions without changing what they do, see {@link ExplosionBlockCache}.
 * Left to Lithium when it's installed, since it optimizes the same code.
 * NeoForge has a second hurtEntities overload that only delegates, hence the "*".
 */
@Mixin(ServerExplosion.class)
public abstract class ServerExplosionMixin {

	@Shadow
	@Final
	private ExplosionDamageCalculator damageCalculator;

	@Shadow
	public abstract float radius();

	@Inject(method = "calculateExplodedPositions", at = @At("HEAD"), cancellable = true)
	private void boosters$calculateFromCache(CallbackInfoReturnable<List<BlockPos>> cir) {
		if (boosters$isActive()) {
			BoostersStats.incrementExplosionsOptimized();
			cir.setReturnValue(new ArrayList<>(boosters$cache().explodedPositions(damageCalculator)));
		}
	}

	@WrapOperation(method = "hurtEntities*", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/level/ServerExplosion;getSeenPercent(Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/entity/Entity;)F"))
	private float boosters$seenPercentFromCache(Vec3 center, Entity entity, Operation<Float> original) {
		if (boosters$isActive()) {
			return boosters$cache().seenPercent(entity);
		}
		return original.call(center, entity);
	}

	@Inject(method = "explode", at = @At("RETURN"))
	private void boosters$releaseCache(CallbackInfoReturnable<Integer> cir) {
		ExplosionBlockCache.release();
	}

	@Unique
	private ExplosionBlockCache boosters$cache() {
		ServerExplosion self = (ServerExplosion) (Object) this;
		return ExplosionBlockCache.of(self, self.level(), self.center(), self.radius());
	}

	@Unique
	private boolean boosters$isActive() {
		BoostersConfig config = BoostersConfig.get();
		return config.enabled && config.fastExplosions && !ModCompat.shouldDeferExplosions()
				&& ExplosionBlockCache.supports(radius());
	}
}
