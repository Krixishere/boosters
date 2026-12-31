package com.boosters.client;

import com.boosters.BoostersConfig;
import com.boosters.BoostersPreset;
import com.boosters.GraphicsProfile;
import com.boosters.HudPosition;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

/**
 * Builds the Cloth Config screen mapping every {@link BoostersConfig} field to a
 * toggle/slider/field, split into one category per optimization feature. All text comes
 * from the lang files: {@code boosters.config.<option>} plus {@code .tooltip}.
 */
public final class BoostersConfigScreen {

	private final BoostersConfig config = BoostersConfig.get();
	/** Untouched field initializers, so the reset arrows can't drift from the real defaults. */
	private final BoostersConfig defaults = new BoostersConfig();
	private final ConfigBuilder builder;
	private final ConfigEntryBuilder entry;
	private ConfigCategory category;

	private BoostersConfigScreen(Screen parent) {
		builder = ConfigBuilder.create()
				.setParentScreen(parent)
				.setTitle(Component.literal("Boosters").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD))
				.setTransparentBackground(true)
				.setAlwaysShowTabs(true)
				.setShouldTabsSmoothScroll(true)
				.setShouldListSmoothScroll(true);
		entry = builder.entryBuilder();
	}

	public static Screen build(Screen parent) {
		return new BoostersConfigScreen(parent).build();
	}

	private Screen build() {
		// Snapshot the preset at open + a holder the preset dropdown writes into, so the
		// saving runnable (which runs after every field's save consumer) can decide whether
		// the user explicitly switched presets or hand-edited a value.
		BoostersPreset presetAtOpen = config.preset;
		BoostersPreset[] selectedPreset = { config.preset };
		GraphicsProfile profileAtOpen = config.graphicsProfile;
		GraphicsProfile[] selectedProfile = { config.graphicsProfile };
		boolean[] startAutoSetup = { false };
		builder.setSavingRunnable(() -> {
			BoostersPreset chosen = selectedPreset[0];
			if (chosen != BoostersPreset.CUSTOM && chosen != presetAtOpen) {
				chosen.applyTo(config);
				config.preset = chosen;
			} else {
				config.preset = BoostersPreset.matching(config);
			}
			GraphicsProfile profile = selectedProfile[0];
			if (profile != GraphicsProfile.CUSTOM && profile != profileAtOpen) {
				profile.applyTo(config);
				config.graphicsProfile = profile;
			} else {
				config.graphicsProfile = GraphicsProfile.matching(config);
			}
			BoostersConfig.save();
			if (startAutoSetup[0]) {
				AutoSetup.request();
			}
		});

		category("presets");
		toggle("enabled", config.enabled, defaults.enabled, v -> config.enabled = v);
		category.addEntry(entry.startEnumSelector(text("preset"), BoostersPreset.class, config.preset)
				.setEnumNameProvider(p -> text("preset." + p.name().toLowerCase(Locale.ROOT)))
				.setDefaultValue(defaults.preset)
				.setSaveConsumer(v -> selectedPreset[0] = v)
				.setTooltip(text("preset.tooltip"))
				.build());
		note("presets.note");
		toggle("autosetup", false, false, v -> startAutoSetup[0] = v);
		toggle("adaptive", config.enableAdaptiveMode, defaults.enableAdaptiveMode, v -> config.enableAdaptiveMode = v);
		slider("adaptive.target", config.adaptiveTargetFps, defaults.adaptiveTargetFps, 20, 240, v -> config.adaptiveTargetFps = v);

		category("graphics");
		note("graphics.note");
		category.addEntry(entry.startEnumSelector(text("graphics.profile"), GraphicsProfile.class, config.graphicsProfile)
				.setEnumNameProvider(p -> text("graphics.profile." + p.name().toLowerCase(Locale.ROOT)))
				.setDefaultValue(defaults.graphicsProfile)
				.setSaveConsumer(v -> selectedProfile[0] = v)
				.setTooltip(text("graphics.profile.tooltip"))
				.build());
		toggle("graphics.water", config.animateWater, defaults.animateWater, v -> config.animateWater = v);
		toggle("graphics.lava", config.animateLava, defaults.animateLava, v -> config.animateLava = v);
		toggle("graphics.fire", config.animateFire, defaults.animateFire, v -> config.animateFire = v);
		toggle("graphics.portals", config.animatePortals, defaults.animatePortals, v -> config.animatePortals = v);
		toggle("graphics.other_blocks", config.animateOtherBlocks, defaults.animateOtherBlocks, v -> config.animateOtherBlocks = v);
		toggle("graphics.weather", config.showWeather, defaults.showWeather, v -> config.showWeather = v);
		toggle("graphics.sun_moon", config.showSunAndMoon, defaults.showSunAndMoon, v -> config.showSunAndMoon = v);
		toggle("graphics.stars", config.showStars, defaults.showStars, v -> config.showStars = v);
		toggle("graphics.fog", config.showDistanceFog, defaults.showDistanceFog, v -> config.showDistanceFog = v);
		toggle("graphics.unfocused", config.limitUnfocusedFps, defaults.limitUnfocusedFps, v -> config.limitUnfocusedFps = v);
		slider("graphics.unfocused_fps", config.unfocusedFps, defaults.unfocusedFps, 5, 120, v -> config.unfocusedFps = v);

		category("explosions");
		toggle("explosions.fast", config.fastExplosions, defaults.fastExplosions, v -> config.fastExplosions = v);
		toggle("explosions.smoke", config.limitExplosionSmoke, defaults.limitExplosionSmoke, v -> config.limitExplosionSmoke = v);
		slider("explosions.smoke_max", config.maxExplosionSmokePerTick, defaults.maxExplosionSmokePerTick, 1, 200, v -> config.maxExplosionSmokePerTick = v);

		category("ai");
		note("ai.note");
		toggle("ai.enabled", config.enableAiThrottle, defaults.enableAiThrottle, v -> config.enableAiThrottle = v);
		slider("ai.start", config.aiThrottleStartDistance, defaults.aiThrottleStartDistance, 4, 128, v -> config.aiThrottleStartDistance = v);
		slider("ai.max", config.aiThrottleMaxDistance, defaults.aiThrottleMaxDistance, 16, 256, v -> config.aiThrottleMaxDistance = v);
		slider("ai.interval_near", config.aiThrottleIntervalTicks, defaults.aiThrottleIntervalTicks, 1, 20, v -> config.aiThrottleIntervalTicks = v);
		slider("ai.interval_far", config.aiThrottleMaxIntervalTicks, defaults.aiThrottleMaxIntervalTicks, 1, 40, v -> config.aiThrottleMaxIntervalTicks = v);
		toggle("ai.skip_fighting", config.aiThrottleSkipFighting, defaults.aiThrottleSkipFighting, v -> config.aiThrottleSkipFighting = v);
		list("ai.exclude", config.aiThrottleExcludeTypes, defaults.aiThrottleExcludeTypes, v -> config.aiThrottleExcludeTypes = v);

		category("entities");
		note("entities.note");
		toggle("entities.enabled", config.enableEntityCulling, defaults.enableEntityCulling, v -> config.enableEntityCulling = v);
		toggle("entities.occlusion", config.enableOcclusionCulling, defaults.enableOcclusionCulling, v -> config.enableOcclusionCulling = v);
		decimal("entities.max", config.entityCullingMaxDistance, defaults.entityCullingMaxDistance, 8.0, 512.0, v -> config.entityCullingMaxDistance = v);
		decimal("entities.detail", config.entityDetailCullDistance, defaults.entityDetailCullDistance, 4.0, 256.0, v -> config.entityDetailCullDistance = v);
		list("entities.exclude", config.entityCullingExcludeTypes, defaults.entityCullingExcludeTypes, v -> config.entityCullingExcludeTypes = v);
		toggle("entities.limit", config.limitVisibleMobs, defaults.limitVisibleMobs, v -> config.limitVisibleMobs = v);
		slider("entities.limit_max", config.maxVisibleMobs, defaults.maxVisibleMobs, 10, 500, v -> config.maxVisibleMobs = v);

		category("block_entities");
		toggle("block_entities.enabled", config.enableBlockEntityThrottle, defaults.enableBlockEntityThrottle, v -> config.enableBlockEntityThrottle = v);
		slider("block_entities.start", config.blockEntityThrottleStartDistance, defaults.blockEntityThrottleStartDistance, 4, 128, v -> config.blockEntityThrottleStartDistance = v);
		slider("block_entities.interval", config.blockEntityThrottleIntervalTicks, defaults.blockEntityThrottleIntervalTicks, 1, 40, v -> config.blockEntityThrottleIntervalTicks = v);
		list("block_entities.exclude", config.blockEntityThrottleExcludeTypes, defaults.blockEntityThrottleExcludeTypes, v -> config.blockEntityThrottleExcludeTypes = v);

		category("items");
		toggle("items.enabled", config.enableItemThrottle, defaults.enableItemThrottle, v -> config.enableItemThrottle = v);
		slider("items.start", config.itemThrottleStartDistance, defaults.itemThrottleStartDistance, 4, 128, v -> config.itemThrottleStartDistance = v);
		slider("items.interval", config.itemThrottleIntervalTicks, defaults.itemThrottleIntervalTicks, 1, 40, v -> config.itemThrottleIntervalTicks = v);

		category("particles");
		note("particles.note");
		toggle("particles.enabled", config.enableParticleReduction, defaults.enableParticleReduction, v -> config.enableParticleReduction = v);
		decimal("particles.density", config.particleDensityMultiplier, defaults.particleDensityMultiplier, 0.0, 1.0, v -> config.particleDensityMultiplier = v);
		decimal("particles.distance", config.particleCullDistance, defaults.particleCullDistance, 2.0, 128.0, v -> config.particleCullDistance = v);

		category("renderers");
		toggle("renderers.enabled", config.enableBlockEntityRendererCulling, defaults.enableBlockEntityRendererCulling, v -> config.enableBlockEntityRendererCulling = v);
		decimal("renderers.multiplier", config.blockEntityRendererDistanceMultiplier, defaults.blockEntityRendererDistanceMultiplier, 0.1, 1.0, v -> config.blockEntityRendererDistanceMultiplier = v);

		category("compat");
		note("compat.note");
		toggle("compat.defer", config.deferToDedicatedEntityCullingMods, defaults.deferToDedicatedEntityCullingMods, v -> config.deferToDedicatedEntityCullingMods = v);
		toggle("compat.sodium", config.extraAggressiveWithSodium, defaults.extraAggressiveWithSodium, v -> config.extraAggressiveWithSodium = v);

		category("debug");
		toggle("debug.hud", config.showHud, defaults.showHud, v -> config.showHud = v);
		category.addEntry(entry.startEnumSelector(text("debug.hud_position"), HudPosition.class, config.hudPosition)
				.setEnumNameProvider(p -> text("debug.hud_position." + p.name().toLowerCase(Locale.ROOT)))
				.setDefaultValue(defaults.hudPosition)
				.setSaveConsumer(v -> config.hudPosition = v)
				.setTooltip(text("debug.hud_position.tooltip"))
				.build());
		toggle("debug.f3", config.showF3Status, defaults.showF3Status, v -> config.showF3Status = v);

		return builder.build();
	}

	private static Component text(String key) {
		return Component.translatable("boosters.config." + key);
	}

	private void category(String key) {
		category = builder.getOrCreateCategory(text("category." + key));
	}

	/** Informational text (as opposed to an option), in a consistent, muted style. */
	private void note(String key) {
		category.addEntry(entry.startTextDescription(
				text(key).copy().withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC)).build());
	}

	private void toggle(String key, boolean value, boolean defaultValue, Consumer<Boolean> save) {
		category.addEntry(entry.startBooleanToggle(text(key), value)
				.setDefaultValue(defaultValue)
				.setSaveConsumer(save)
				.setTooltip(text(key + ".tooltip"))
				.build());
	}

	private void slider(String key, int value, int defaultValue, int min, int max, Consumer<Integer> save) {
		category.addEntry(entry.startIntSlider(text(key), value, min, max)
				.setDefaultValue(defaultValue)
				.setSaveConsumer(save)
				.setTooltip(text(key + ".tooltip"))
				.build());
	}

	private void decimal(String key, double value, double defaultValue, double min, double max, Consumer<Double> save) {
		category.addEntry(entry.startDoubleField(text(key), value)
				.setMin(min).setMax(max)
				.setDefaultValue(defaultValue)
				.setSaveConsumer(save)
				.setTooltip(text(key + ".tooltip"))
				.build());
	}

	private void list(String key, List<String> value, List<String> defaultValue, Consumer<List<String>> save) {
		category.addEntry(entry.startStrList(text(key), value)
				.setDefaultValue(defaultValue)
				.setSaveConsumer(v -> save.accept(List.copyOf(v)))
				.setTooltip(text(key + ".tooltip"))
				.build());
	}
}
