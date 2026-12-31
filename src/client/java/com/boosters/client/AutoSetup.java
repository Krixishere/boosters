package com.boosters.client;

import com.boosters.BoostersConfig;
import com.boosters.BoostersPreset;
import com.boosters.GraphicsProfile;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.Locale;

/**
 * Tries presets from best looking to fastest and keeps the first one that reaches the target FPS.
 * Measures wherever the player is standing, so the result only fits places like that.
 *
 * <p>Nothing is saved before the end: cancelling just reads the config file again.
 */
public final class AutoSetup {

	private record Step(BoostersPreset preset, GraphicsProfile profile) {
	}

	private static final List<Step> STEPS = List.of(
			new Step(BoostersPreset.QUALITY, GraphicsProfile.FULL),
			new Step(BoostersPreset.BALANCED, GraphicsProfile.FULL),
			new Step(BoostersPreset.PERFORMANCE, GraphicsProfile.FULL),
			new Step(BoostersPreset.PERFORMANCE, GraphicsProfile.LIGHT),
			new Step(BoostersPreset.EXTREME, GraphicsProfile.LIGHT),
			new Step(BoostersPreset.EXTREME, GraphicsProfile.POTATO));

	/** The FPS counter covers the past second, so the first reading has to start well after the switch. */
	private static final int SETTLE_TICKS = 40;
	private static final int SAMPLE_INTERVAL_TICKS = 20;
	private static final int SAMPLES = 3;
	/** Differences below this are noise, not worth worse graphics. */
	private static final double CLOSE_ENOUGH = 0.95;

	private static final double[] results = new double[STEPS.size()];

	private static boolean requested;
	private static int step = -1;
	private static int ticks;
	private static boolean adaptiveMode;

	private AutoSetup() {
	}

	public static boolean isRunning() {
		return step >= 0;
	}

	/** Starts as soon as the player is back in the game. */
	static void request() {
		requested = true;
	}

	private static void start() {
		BoostersConfig config = BoostersConfig.get();
		adaptiveMode = config.enableAdaptiveMode;
		config.enableAdaptiveMode = false;
		config.enabled = true;
		begin(0);
	}

	static void cancel(Minecraft client) {
		requested = false;
		if (!isRunning()) {
			return;
		}
		step = -1;
		BoostersConfig.load();
		show(client, Component.translatable("boosters.autosetup.cancelled"));
	}

	static void tick(Minecraft client) {
		if (requested && client.level != null && !ClientCompat.isScreenOpen(client)) {
			requested = false;
			start();
		}
		if (!isRunning()) {
			return;
		}
		if (client.level == null || ClientCompat.isScreenOpen(client) || !client.isWindowActive()) {
			cancel(client);
			return;
		}
		if (ticks % SAMPLE_INTERVAL_TICKS == 0) {
			show(client, Component.translatable("boosters.autosetup.progress", step + 1, STEPS.size()));
		}
		ticks++;
		if (ticks > SETTLE_TICKS && (ticks - SETTLE_TICKS) % SAMPLE_INTERVAL_TICKS == 0) {
			results[step] += (double) client.getFps() / SAMPLES;
		}
		if (ticks < SETTLE_TICKS + SAMPLES * SAMPLE_INTERVAL_TICKS) {
			return;
		}
		int target = AdaptiveDistance.reachableTarget(client, BoostersConfig.get().adaptiveTargetFps);
		if (results[step] >= target * CLOSE_ENOUGH) {
			finish(client, step);
		} else if (step + 1 < STEPS.size()) {
			begin(step + 1);
		} else {
			finish(client, pick(results));
		}
	}

	/** The best looking step that is about as fast as the fastest one. */
	static int pick(double[] fps) {
		double best = 0.0;
		for (double value : fps) {
			best = Math.max(best, value);
		}
		int chosen = 0;
		while (fps[chosen] < best * CLOSE_ENOUGH) {
			chosen++;
		}
		return chosen;
	}

	private static void begin(int index) {
		step = index;
		ticks = 0;
		results[index] = 0.0;
		apply(STEPS.get(index));
	}

	private static void apply(Step chosen) {
		BoostersConfig config = BoostersConfig.get();
		chosen.preset.applyTo(config);
		config.preset = chosen.preset;
		chosen.profile.applyTo(config);
		config.graphicsProfile = chosen.profile;
	}

	private static void finish(Minecraft client, int index) {
		Step chosen = STEPS.get(index);
		apply(chosen);
		BoostersConfig.get().enableAdaptiveMode = adaptiveMode;
		BoostersConfig.save();
		step = -1;
		show(client, Component.translatable("boosters.autosetup.done", chosen.preset.displayName(),
				Component.translatable("boosters.config.graphics.profile." + chosen.profile.name().toLowerCase(Locale.ROOT)),
				Math.round(results[index])));
	}

	private static void show(Minecraft client, Component message) {
		ClientCompat.showMessage(client, message);
	}
}
