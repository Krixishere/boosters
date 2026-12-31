package com.boosters.mixin;

import com.boosters.BoostersConfig;
import com.boosters.BoostersStats;
import com.boosters.compat.ModCompat;
import com.boosters.util.ThrottleUtil;
import net.minecraft.world.entity.ExperienceOrb;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Throttles XP orbs lying still far from every player, with the same settings and the
 * same rules (moving orbs tick normally, the despawn timer keeps running) as
 * {@link ItemEntityThrottleMixin}.
 */
@Mixin(ExperienceOrb.class)
public abstract class ExperienceOrbThrottleMixin {

	/** Vanilla only scans for orbs to merge with when tickCount % 20 == 1. */
	@Unique
	private static final int MERGE_INTERVAL_TICKS = 20;

	@Shadow
	private int age;

	@Unique
	private int boosters$cachedInterval = 1;

	@Unique
	private long boosters$nextRecheckTick = Long.MIN_VALUE;

	@Inject(method = "tick", at = @At("HEAD"), cancellable = true)
	private void boosters$throttleTick(CallbackInfo ci) {
		BoostersConfig config = BoostersConfig.get();
		if (!config.enabled || !config.enableItemThrottle) {
			return;
		}

		ExperienceOrb self = (ExperienceOrb) (Object) this;
		if (!ThrottleUtil.isResting(self)) {
			return;
		}

		if (self.tickCount >= boosters$nextRecheckTick) {
			double startDistance = config.itemThrottleStartDistance * ModCompat.distanceMultiplier();
			boosters$cachedInterval = ThrottleUtil.intervalForNearestPlayer(self.level(), self.getX(), self.getY(),
					self.getZ(), startDistance, startDistance * 3.0, 1, config.itemThrottleIntervalTicks);
			boosters$nextRecheckTick = ThrottleUtil.nextRecheck(self.tickCount, self.getId());
		}

		if (self.tickCount % MERGE_INTERVAL_TICKS == 1
				|| ThrottleUtil.shouldTick(self.tickCount, self.getId(), boosters$cachedInterval)) {
			return;
		}

		age++;
		BoostersStats.incrementItemTicksSkipped();
		ci.cancel();
	}
}
