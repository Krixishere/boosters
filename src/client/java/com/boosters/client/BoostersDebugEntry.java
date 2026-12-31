package com.boosters.client;

import com.boosters.BoostersConfig;
import com.boosters.BoostersStats;
import com.boosters.compat.ModCompat;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.gui.components.debug.DebugGroup;
import net.minecraft.client.gui.components.debug.DebugScreenDisplayer;
import net.minecraft.client.gui.components.debug.DebugScreenEntry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;

/** The "Boosters" group on the F3 screen: what the mod is skipping right now, per second. */
public final class BoostersDebugEntry implements DebugScreenEntry {

	public static final ResourceKey<DebugScreenEntry> KEY = ResourceKey.create(
			ClientRegistries.DEBUG_SCREEN_ENTRY, Identifier.fromNamespaceAndPath("boosters", "status"));

	private static final DebugGroup GROUP = DebugGroup.Builder.titled("Boosters " + version()).withAccentColor(0xFFAA00).build();

	private static String version() {
		return FabricLoader.getInstance().getModContainer("boosters")
				.map(c -> c.getMetadata().getVersion().getFriendlyString())
				.orElse("?");
	}

	@Override
	public void display(DebugScreenDisplayer displayer, Level serverOrClientLevel, LevelChunk clientChunk,
			LevelChunk serverChunk) {
		BoostersConfig config = BoostersConfig.get();
		if (!config.showF3Status) {
			return;
		}
		if (!config.enabled) {
			displayer.addToGroup(GROUP, "Disabled (master switch off)");
			return;
		}

		displayer.addFactToGroup(GROUP, "Preset", fact -> fact.value(config.preset.displayName()));
		if (config.enableAdaptiveMode) {
			displayer.addFactToGroup(GROUP, "Adaptive distance",
					fact -> fact.value(AdaptiveDistance.scalePercent()).text("%"));
		}
		skipped(displayer, "AI steps skipped", BoostersStats.aiStepsSkippedPerSecond());
		skipped(displayer, "Block entity ticks skipped", BoostersStats.blockEntityTicksSkippedPerSecond());
		skipped(displayer, "Item/XP orb ticks skipped", BoostersStats.itemTicksSkippedPerSecond());
		skipped(displayer, "Entity draws culled", BoostersStats.entitiesCulledPerSecond());
		skipped(displayer, "Hidden behind blocks", BoostersStats.hiddenBehindBlocksPerSecond());
		skipped(displayer, "Particles dropped", BoostersStats.particlesDroppedPerSecond());
		skipped(displayer, "Explosions sped up", BoostersStats.explosionsOptimizedPerSecond());
		displayer.addFactToGroup(GROUP, "Detected mods", fact -> fact.value(ModCompat.detectedModsSummary()));
		if (ModCompat.shouldDeferEntityCulling()) {
			displayer.addToGroup(GROUP, "Entity culling left to EntityCulling");
		}
	}

	private static void skipped(DebugScreenDisplayer displayer, String name, long perSecond) {
		displayer.addFactToGroup(GROUP, name, fact -> fact.value(perSecond).text("/s"));
	}

	@Override
	public boolean isAllowed(boolean reducedDebugInfo) {
		return true;
	}
}
