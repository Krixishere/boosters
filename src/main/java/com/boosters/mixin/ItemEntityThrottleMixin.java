package com.boosters.mixin;

import com.boosters.BoostersConfig;
import com.boosters.BoostersStats;
import com.boosters.compat.ModCompat;
import com.boosters.util.ThrottleUtil;
import net.minecraft.world.entity.item.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Throttles dropped items that are lying still far from every player (uncollected
 * farm/mob-drop piles). Moving items always tick, so water streams and item elevators
 * keep their speed no matter how far away the player is.
 *
 * <p>The despawn and pickup timers keep running on skipped ticks. Otherwise a throttled
 * pile would live several times longer than vanilla's 5 minutes and end up adding lag.
 */
@Mixin(ItemEntity.class)
public abstract class ItemEntityThrottleMixin {

	/** Vanilla only tries to merge a resting item when tickCount is a multiple of this. */
	@Unique
	private static final int MERGE_INTERVAL_TICKS = 40;
	@Unique
	private static final int INFINITE_LIFETIME = -32768;
	@Unique
	private static final int INFINITE_PICKUP_DELAY = 32767;

	@Shadow
	private int age;

	@Shadow
	private int pickupDelay;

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

		ItemEntity self = (ItemEntity) (Object) this;
		if (!ThrottleUtil.isResting(self)) {
			return;
		}

		if (self.tickCount >= boosters$nextRecheckTick) {
			double startDistance = config.itemThrottleStartDistance * ModCompat.distanceMultiplier();
			boosters$cachedInterval = ThrottleUtil.intervalForNearestPlayer(self.level(), self.getX(), self.getY(),
					self.getZ(), startDistance, startDistance * 3.0, 1, config.itemThrottleIntervalTicks);
			boosters$nextRecheckTick = ThrottleUtil.nextRecheck(self.tickCount, self.getId());
		}

		if (self.tickCount % MERGE_INTERVAL_TICKS == 0
				|| ThrottleUtil.shouldTick(self.tickCount, self.getId(), boosters$cachedInterval)) {
			return;
		}

		if (age != INFINITE_LIFETIME) {
			age++;
		}
		if (pickupDelay > 0 && pickupDelay != INFINITE_PICKUP_DELAY) {
			pickupDelay--;
		}
		BoostersStats.incrementItemTicksSkipped();
		ci.cancel();
	}
}
