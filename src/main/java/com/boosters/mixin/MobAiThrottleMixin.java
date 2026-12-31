package com.boosters.mixin;

import com.boosters.BoostersConfig;
import com.boosters.BoostersStats;
import com.boosters.compat.ModCompat;
import com.boosters.util.EntityTypeFilter;
import com.boosters.util.ThrottleUtil;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.control.JumpControl;
import net.minecraft.world.entity.ai.control.LookControl;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Extends vanilla's existing "every other tick" goal-selector throttle (see
 * Mob#serverAiStep) with an additional distance-based throttle: mobs far from
 * every player skip the expensive decision making (sensing, goal/target selectors,
 * brains) on most ticks.
 *
 * <p>The cheap part still runs on skipped ticks: a mob keeps the walking input it was last
 * given, so without navigation and controls it would walk blindly past its path (and off
 * ledges) until its next AI step. The idle timer has to advance too, since vanilla only
 * despawns distant mobs once it passes 600 - leaving it behind would clog the mob cap.
 */
@Mixin(Mob.class)
public abstract class MobAiThrottleMixin {

	@Unique
	private static final EntityTypeFilter boosters$excluded = new EntityTypeFilter();

	@Shadow
	protected PathNavigation navigation;

	@Shadow
	protected MoveControl moveControl;

	@Shadow
	protected LookControl lookControl;

	@Shadow
	protected JumpControl jumpControl;

	@Shadow
	public abstract boolean isLookControlActive();

	@Unique
	private int boosters$cachedInterval = 1;

	@Unique
	private long boosters$nextRecheckTick = Long.MIN_VALUE;

	@Inject(method = "serverAiStep", at = @At("HEAD"), cancellable = true)
	private void boosters$throttleAiStep(CallbackInfo ci) {
		BoostersConfig config = BoostersConfig.get();
		if (!config.enabled || !config.enableAiThrottle) {
			return;
		}

		Mob self = (Mob) (Object) this;

		if (self.tickCount >= boosters$nextRecheckTick) {
			boosters$cachedInterval = boosters$computeInterval(self, config);
			boosters$nextRecheckTick = ThrottleUtil.nextRecheck(self.tickCount, self.getId());
		}

		if (ThrottleUtil.shouldTick(self.tickCount, self.getId(), boosters$cachedInterval)
				|| config.aiThrottleSkipFighting && self.getTarget() != null) {
			return;
		}

		BoostersStats.incrementAiStepsSkipped();
		ci.cancel();

		self.setNoActionTime(self.getNoActionTime() + 1);
		navigation.tick();
		moveControl.tick();
		if (isLookControlActive()) {
			lookControl.tick();
		}
		jumpControl.tick();
	}

	@Unique
	private static int boosters$computeInterval(Mob self, BoostersConfig config) {
		if (boosters$excluded.matches(self, config.aiThrottleExcludeTypes)) {
			return 1;
		}
		double distanceMultiplier = ModCompat.distanceMultiplier();
		return ThrottleUtil.intervalForNearestPlayer(self.level(), self.getX(), self.getY(), self.getZ(),
				config.aiThrottleStartDistance * distanceMultiplier, config.aiThrottleMaxDistance * distanceMultiplier,
				config.aiThrottleIntervalTicks, config.aiThrottleMaxIntervalTicks);
	}
}
