package com.boosters.mixin;

import com.boosters.BoostersConfig;
import com.boosters.BoostersStats;
import com.boosters.compat.ModCompat;
import com.boosters.util.ThrottleUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Throttles ticking of block entities far from every player. Types that are
 * timing-sensitive or visibly animated (hoppers, pistons, beacons, ...) are
 * excluded via {@link BoostersConfig#blockEntityThrottleExcludeTypes}.
 *
 * <p>The exclusion check and nearest-player search only run every few ticks: both the
 * type name lookup and the search cost more than most block entities' own tick.
 */
@Mixin(targets = "net.minecraft.world.level.chunk.LevelChunk$BoundTickingBlockEntity")
public abstract class BlockEntityThrottleMixin {

	@Shadow
	@Final
	private BlockEntity blockEntity;

	@Shadow
	public abstract BlockPos getPos();

	@Shadow
	public abstract String getType();

	@Unique
	private int boosters$cachedInterval = 1;

	@Unique
	private long boosters$nextRecheckTick = Long.MIN_VALUE;

	@Inject(method = "tick", at = @At("HEAD"), cancellable = true)
	private void boosters$throttleTick(CallbackInfo ci) {
		BoostersConfig config = BoostersConfig.get();
		if (!config.enabled || !config.enableBlockEntityThrottle) {
			return;
		}

		Level level = blockEntity.getLevel();
		if (level == null) {
			return;
		}

		long gameTime = level.getGameTime();
		int salt = getPos().hashCode();

		if (gameTime >= boosters$nextRecheckTick) {
			boosters$cachedInterval = boosters$computeInterval(level, config);
			boosters$nextRecheckTick = ThrottleUtil.nextRecheck(gameTime, salt);
		}

		if (!ThrottleUtil.shouldTick(gameTime, salt, boosters$cachedInterval)) {
			BoostersStats.incrementBlockEntityTicksSkipped();
			ci.cancel();
		}
	}

	@Unique
	private int boosters$computeInterval(Level level, BoostersConfig config) {
		String type = getType();
		for (String excluded : config.blockEntityThrottleExcludeTypes) {
			if (type.contains(excluded)) {
				return 1;
			}
		}
		BlockPos pos = getPos();
		double startDistance = config.blockEntityThrottleStartDistance * ModCompat.distanceMultiplier();
		return ThrottleUtil.intervalForNearestPlayer(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
				startDistance, startDistance * 3.0, 1, config.blockEntityThrottleIntervalTicks);
	}
}
