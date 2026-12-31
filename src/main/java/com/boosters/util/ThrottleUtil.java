package com.boosters.util;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public final class ThrottleUtil {
	/** Re-deriving the distance every tick costs more than the throttling saves, so callers cache the interval this long. */
	private static final int RECHECK_INTERVAL_TICKS = 10;
	private static final double UNLIMITED_RADIUS = -1.0;
	private static final double RESTING_SPEED_SQR = 1.0E-4;

	private ThrottleUtil() {
	}

	/**
	 * Linearly scales the tick interval between minInterval (at/below startDistance)
	 * and maxInterval (at/above maxDistance).
	 */
	public static int intervalForDistance(double distance, double startDistance, double maxDistance,
			int minInterval, int maxInterval) {
		if (distance <= startDistance) {
			return 1;
		}
		if (distance >= maxDistance || maxDistance <= startDistance) {
			return maxInterval;
		}
		double t = (distance - startDistance) / (maxDistance - startDistance);
		return (int) Math.round(minInterval + t * (maxInterval - minInterval));
	}

	/** Same as {@link #intervalForDistance}, measured from the nearest non-spectator player to the given position. */
	public static int intervalForNearestPlayer(Level level, double x, double y, double z, double startDistance,
			double maxDistance, int minInterval, int maxInterval) {
		Player nearest = level.getNearestPlayer(x, y, z, UNLIMITED_RADIUS, false);
		double distance = nearest == null ? maxDistance : Math.sqrt(nearest.distanceToSqr(x, y, z));
		return intervalForDistance(distance, startDistance, maxDistance, minInterval, maxInterval);
	}

	/** On the ground and not being pushed, falling or bouncing. */
	public static boolean isResting(Entity entity) {
		return entity.onGround() && entity.getDeltaMovement().lengthSqr() < RESTING_SPEED_SQR;
	}

	/** Salted so that everything loaded on the same tick doesn't also search for players on the same tick. */
	public static long nextRecheck(long now, int salt) {
		return now + RECHECK_INTERVAL_TICKS + Math.floorMod(salt, 4);
	}

	/**
	 * Spreads throttled updates across ticks using a per-object salt (e.g. entity id)
	 * so that every throttled entity doesn't recompute on the same world tick.
	 */
	public static boolean shouldTick(long gameTime, int salt, int interval) {
		if (interval <= 1) {
			return true;
		}
		return Math.floorMod(gameTime + salt, interval) == 0;
	}
}
