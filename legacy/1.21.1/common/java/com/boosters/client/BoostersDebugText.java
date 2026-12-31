package com.boosters.client;

import com.boosters.BoostersConfig;
import com.boosters.BoostersStats;
import com.boosters.compat.ModCompat;
import net.minecraft.ChatFormatting;

import java.util.List;

/** The F3 lines: active preset and how much work was skipped during the last second. */
public final class BoostersDebugText {

	private BoostersDebugText() {
	}

	public static void append(List<String> lines) {
		BoostersConfig config = BoostersConfig.get();
		lines.add("");
		if (!config.enabled) {
			lines.add(ChatFormatting.UNDERLINE + "Boosters" + ChatFormatting.RESET + " disabled (master switch off)");
			return;
		}
		lines.add(ChatFormatting.UNDERLINE + "Boosters" + ChatFormatting.RESET + " " + config.preset.displayName()
				+ (config.enableAdaptiveMode ? ", adaptive distance " + AdaptiveDistance.scalePercent() + "%" : ""));
		lines.add("Skipped/s: AI " + BoostersStats.aiStepsSkippedPerSecond()
				+ ", block entities " + BoostersStats.blockEntityTicksSkippedPerSecond()
				+ ", items/XP " + BoostersStats.itemTicksSkippedPerSecond()
				+ ", particles " + BoostersStats.particlesDroppedPerSecond());
		lines.add("Entities culled/s: " + BoostersStats.entitiesCulledPerSecond()
				+ ", behind blocks " + BoostersStats.hiddenBehindBlocksPerSecond()
				+ ", explosions sped up " + BoostersStats.explosionsOptimizedPerSecond());
		lines.add("Detected mods: " + ModCompat.detectedModsSummary());
	}
}
