package com.boosters.client;

import com.boosters.BoostersConfig;
import com.boosters.compat.ModCompat;
import com.mojang.blaze3d.platform.Monitor;
import net.minecraft.client.Minecraft;

/**
 * Adaptive mode: while FPS stays below the target, client-side render distances (entities,
 * nametags, particles, block entity renderers) shrink step by step, and recover once the
 * target is met again. Gameplay throttling never depends on FPS.
 */
public final class AdaptiveDistance {

	private static final double MIN_SCALE = 0.5;
	private static final double STEP_DOWN = 0.1;
	// Recovering much slower than shrinking keeps distances from visibly oscillating.
	private static final double STEP_UP = 0.02;
	private static final double TOLERANCE = 0.9;

	private static double scale = 1.0;

	private AdaptiveDistance() {
	}

	/** Called once per second. */
	static void update(Minecraft client) {
		BoostersConfig config = BoostersConfig.get();
		if (!config.enabled || !config.enableAdaptiveMode) {
			scale = 1.0;
			return;
		}
		if (client.level == null || client.isPaused() || !client.isWindowActive()) {
			return;
		}
		scale = nextScale(scale, client.getFps(), reachableTarget(client, config.adaptiveTargetFps));
	}

	static double nextScale(double current, int fps, int targetFps) {
		if (fps < targetFps * TOLERANCE) {
			return Math.max(MIN_SCALE, current - STEP_DOWN);
		}
		if (fps >= targetFps) {
			return Math.min(1.0, current + STEP_UP);
		}
		return current;
	}

	/** A target above the player's own FPS cap could never be met, which would pin the scale at its minimum. */
	private static int reachableTarget(Minecraft client, int targetFps) {
		int target = Math.min(targetFps, client.options.framerateLimit().get());
		Monitor monitor = client.options.enableVsync().get() ? client.getWindow().findBestMonitor() : null;
		if (monitor != null && monitor.currentMode().getRefreshRate() > 0) {
			target = Math.min(target, (int) monitor.currentMode().getRefreshRate());
		}
		// The FPS counter hovers just under a cap even when nothing is wrong.
		return target == targetFps ? target : target - 2;
	}

	/** Multiplier for every client-side render distance threshold. */
	public static double multiplier() {
		return ModCompat.distanceMultiplier() * scale;
	}

	static int scalePercent() {
		return (int) Math.round(scale * 100.0);
	}
}
