package com.boosters.client;

import com.boosters.BoostersConfig;
import com.boosters.BoostersStats;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

/** Key mappings and everything that runs on the client tick; the loader entrypoints only register these. */
public final class BoostersClientTick {

	public static final KeyMapping OPEN_CONFIG = new KeyMapping("key.boosters.open_config",
			InputConstants.KEY_SEMICOLON, KeyMapping.Category.MISC);
	/** Unbound by default. */
	public static final KeyMapping TOGGLE = new KeyMapping("key.boosters.toggle",
			InputConstants.UNKNOWN.getValue(), KeyMapping.Category.MISC);

	private static final int TICKS_PER_SECOND = 20;
	private static int tickCounter;

	private BoostersClientTick() {
	}

	public static void onClientTick(Minecraft client) {
		while (OPEN_CONFIG.consumeClick()) {
			if (client.canInterruptScreen()) {
				AutoSetup.cancel(client);
				client.setScreenAndShow(BoostersConfigScreen.build(null));
			}
		}
		while (TOGGLE.consumeClick()) {
			AutoSetup.cancel(client);
			toggle(client);
		}

		OcclusionCulling.tick(client);
		MobLimit.tick();
		AutoSetup.tick(client);
		if (client.level == null) {
			PerformanceHud.reset();
		}
		if (++tickCounter >= TICKS_PER_SECOND) {
			tickCounter = 0;
			BoostersStats.snapshotAndReset();
			AdaptiveDistance.update(client);
		}
	}

	private static void toggle(Minecraft client) {
		BoostersConfig config = BoostersConfig.get();
		config.enabled = !config.enabled;
		BoostersConfig.save();
		ClientCompat.showMessage(client,
				Component.translatable(config.enabled ? "boosters.toggled.on" : "boosters.toggled.off"));
	}
}
