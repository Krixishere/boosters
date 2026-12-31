package com.boosters.client;

import com.boosters.BoostersConfig;
import it.unimi.dsi.fastutil.doubles.DoubleArrayList;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;

/**
 * Draws only the nearest mobs when too many are in view, which distance limits can't help with
 * in a farm right in front of you.
 *
 * <p>Mobs arrive one by one and unsorted, so the cutoff distance comes from the mobs that were
 * in view during the previous tick.
 */
public final class MobLimit {

	/** A mob that is already drawn stays until it's clearly past the cutoff, so it doesn't flicker. */
	private static final double KEEP_FACTOR = 1.05;

	private static final IntOpenHashSet seen = new IntOpenHashSet();
	private static final DoubleArrayList distances = new DoubleArrayList();
	private static final IntOpenHashSet drawn = new IntOpenHashSet();
	private static double cutoff = Double.MAX_VALUE;

	private MobLimit() {
	}

	static void tick() {
		int limit = BoostersConfig.get().maxVisibleMobs;
		if (distances.size() > limit) {
			distances.sort(null);
			cutoff = distances.getDouble(limit - 1);
		} else {
			cutoff = Double.MAX_VALUE;
		}
		seen.clear();
		distances.clear();
	}

	/** Expects only mobs that would be drawn otherwise. */
	public static boolean allows(int id, double distanceSq) {
		if (seen.add(id)) {
			distances.add(distanceSq);
		}
		if (distanceSq <= cutoff || drawn.contains(id) && distanceSq <= cutoff * KEEP_FACTOR) {
			drawn.add(id);
			return true;
		}
		drawn.remove(id);
		return false;
	}
}
