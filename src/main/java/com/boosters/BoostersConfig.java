package com.boosters;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.annotations.SerializedName;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Objects;

public final class BoostersConfig {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Path PATH = FabricLoader.getInstance().getConfigDir().resolve("boosters.json");

	public static final List<String> DEFAULT_AI_EXCLUDES = List.of("minecraft:wither", "minecraft:warden");
	public static final List<String> DEFAULT_CULLING_EXCLUDES = List.of("minecraft:player", "minecraft:ender_dragon",
			"minecraft:wither", "minecraft:end_crystal", "minecraft:ghast", "minecraft:lightning_bolt");
	public static final List<String> DEFAULT_BLOCK_ENTITY_EXCLUDES = List.of("hopper", "piston", "beacon", "conduit",
			"brewing_stand", "sculk_sensor", "sculk_shrieker");

	private static BoostersConfig instance = new BoostersConfig();

	/** Master switch. When off, every throttle/cull mixin below is a no-op, regardless of its own toggle. */
	public boolean enabled = true;

	// --- Active preset (Quality/Balanced/Performance/Extreme, or Custom) ---
	public BoostersPreset preset = BoostersPreset.PERFORMANCE;

	// --- Mob AI throttling (server/logic side, works in singleplayer too) ---
	public boolean enableAiThrottle = true;
	/** Distance from the nearest player (blocks) at which AI throttling starts kicking in. */
	public int aiThrottleStartDistance = 24;
	/** Distance at which AI throttling reaches its maximum (slowest) interval. */
	public int aiThrottleMaxDistance = 96;
	/** How many ticks between goal-selector updates for the closest throttled mobs. */
	public int aiThrottleIntervalTicks = 3;
	/** How many ticks between goal-selector updates for the farthest mobs (at/beyond max distance). */
	public int aiThrottleMaxIntervalTicks = 16;
	/** Mobs that currently have an attack target always run their full AI. */
	public boolean aiThrottleSkipFighting = true;
	/** Entity ids whose AI is never throttled. */
	public List<String> aiThrottleExcludeTypes = DEFAULT_AI_EXCLUDES;

	// --- Client-side entity render culling ---
	public boolean enableEntityCulling = true;
	/** Entities farther than this from the camera are never rendered, regardless of visibility. */
	public double entityCullingMaxDistance = 72.0;
	/** Beyond this distance, skip nameplates/extra decoration rendering even if the entity itself is drawn. */
	public double entityDetailCullDistance = 32.0;
	/** Entity ids that are rendered at any distance vanilla allows. */
	public List<String> entityCullingExcludeTypes = DEFAULT_CULLING_EXCLUDES;

	/** Skips entities and block entities that are completely behind solid blocks. */
	public boolean enableOcclusionCulling = true;
	/** Draws only the nearest mobs when more than {@link #maxVisibleMobs} are in view. */
	public boolean limitVisibleMobs = false;
	public int maxVisibleMobs = 100;

	// --- Block entity (chest, furnace, sign, etc.) tick throttling ---
	public boolean enableBlockEntityThrottle = true;
	public int blockEntityThrottleStartDistance = 32;
	public int blockEntityThrottleIntervalTicks = 6;
	/**
	 * Block entity type names (substring match) that are never throttled because
	 * players notice their timing directly (item movement, redstone, animations).
	 */
	public List<String> blockEntityThrottleExcludeTypes = DEFAULT_BLOCK_ENTITY_EXCLUDES;

	// --- Dropped item / XP orb tick throttling (server/logic side) ---
	public boolean enableItemThrottle = true;
	/** Distance from the nearest player (blocks) at which item/orb throttling starts kicking in. */
	public int itemThrottleStartDistance = 32;
	/** How many ticks between updates for the farthest items/orbs (at/beyond 3x the start distance). */
	public int itemThrottleIntervalTicks = 6;

	// --- Particle reduction (client-side) ---
	public boolean enableParticleReduction = true;
	/** Fraction of particles that are actually allowed to spawn, 0.0-1.0. */
	public double particleDensityMultiplier = 0.35;
	/** Particles requested farther than this from the camera are always dropped. */
	public double particleCullDistance = 24.0;

	// --- Block entity renderer (chest lids, sign text, skulls, ...) view distance ---
	public boolean enableBlockEntityRendererCulling = true;
	/** Multiplier applied to vanilla's default 64-block BER view distance (0.1-1.0). */
	public double blockEntityRendererDistanceMultiplier = 0.35;

	// --- Adaptive mode (client-side): pull render distances in further while FPS is below the target ---
	public boolean enableAdaptiveMode = false;
	public int adaptiveTargetFps = 60;

	// --- Explosions ---
	/** Server side: reads each block once per explosion instead of once per ray step. Same result, less work. */
	public boolean fastExplosions = true;
	/** Client side: smoke clouds started per tick. Only mass explosions ever reach it. */
	public boolean limitExplosionSmoke = true;
	public int maxExplosionSmokePerTick = 32;

	// --- Graphics (client-side, cosmetic) ---
	public GraphicsProfile graphicsProfile = GraphicsProfile.FULL;
	public boolean animateWater = true;
	public boolean animateLava = true;
	public boolean animateFire = true;
	public boolean animatePortals = true;
	public boolean animateOtherBlocks = true;
	public boolean showWeather = true;
	public boolean showSunAndMoon = true;
	public boolean showStars = true;
	public boolean showDistanceFog = true;
	public boolean limitUnfocusedFps = false;
	public int unfocusedFps = 30;

	// --- FPS and server lag counter ---
	public boolean showHud = false;
	public HudPosition hudPosition = HudPosition.TOP_LEFT;

	// --- Compatibility with other optimization mods ---
	/** When a dedicated entity-culling mod is detected, let it own culling instead of fighting it. */
	public boolean deferToDedicatedEntityCullingMods = true;
	/**
	 * When Sodium is detected, pull all distance thresholds in further (see
	 * {@code ModCompat#distanceMultiplier()}). Sodium removes the GPU-side rendering
	 * bottleneck, so throttling the CPU-side work harder pays off more with it installed.
	 */
	@SerializedName(value = "extraAggressiveWithSodium", alternate = "extraAggressiveWithEmbeddium")
	public boolean extraAggressiveWithSodium = true;

	// --- F3 debug screen status line ---
	public boolean showF3Status = true;

	public static BoostersConfig get() {
		return instance;
	}

	public static void load() {
		if (Files.exists(PATH)) {
			try (Reader reader = Files.newBufferedReader(PATH, StandardCharsets.UTF_8)) {
				BoostersConfig loaded = GSON.fromJson(reader, BoostersConfig.class);
				if (loaded != null) {
					loaded.sanitize();
					instance = loaded;
				}
			} catch (IOException | RuntimeException e) {
				BoostersMod.LOGGER.warn("Failed to load boosters.json, using default values", e);
				backUpBrokenFile();
			}
		}
		save();
	}

	/** {@link #load()} rewrites the file right after this, which would otherwise wipe a hand-edited config over one typo. */
	private static void backUpBrokenFile() {
		Path backup = PATH.resolveSibling("boosters.json.broken");
		try {
			Files.copy(PATH, backup, StandardCopyOption.REPLACE_EXISTING);
			BoostersMod.LOGGER.warn("Kept a copy of the unreadable config at {}", backup);
		} catch (IOException e) {
			BoostersMod.LOGGER.warn("Failed to back up the unreadable boosters.json", e);
		}
	}

	/** Pulls hand-edited values back into the ranges the settings screen allows. */
	private void sanitize() {
		preset = Objects.requireNonNullElse(preset, BoostersPreset.CUSTOM);
		aiThrottleStartDistance = Math.clamp(aiThrottleStartDistance, 4, 128);
		aiThrottleMaxDistance = Math.clamp(aiThrottleMaxDistance, 16, 256);
		aiThrottleIntervalTicks = Math.clamp(aiThrottleIntervalTicks, 1, 20);
		aiThrottleMaxIntervalTicks = Math.clamp(aiThrottleMaxIntervalTicks, 1, 40);
		aiThrottleExcludeTypes = withoutNulls(aiThrottleExcludeTypes, DEFAULT_AI_EXCLUDES);
		entityCullingMaxDistance = Math.clamp(entityCullingMaxDistance, 8.0, 512.0);
		entityDetailCullDistance = Math.clamp(entityDetailCullDistance, 4.0, 256.0);
		entityCullingExcludeTypes = withoutNulls(entityCullingExcludeTypes, DEFAULT_CULLING_EXCLUDES);
		blockEntityThrottleStartDistance = Math.clamp(blockEntityThrottleStartDistance, 4, 128);
		blockEntityThrottleIntervalTicks = Math.clamp(blockEntityThrottleIntervalTicks, 1, 40);
		blockEntityThrottleExcludeTypes = withoutNulls(blockEntityThrottleExcludeTypes, DEFAULT_BLOCK_ENTITY_EXCLUDES);
		itemThrottleStartDistance = Math.clamp(itemThrottleStartDistance, 4, 128);
		itemThrottleIntervalTicks = Math.clamp(itemThrottleIntervalTicks, 1, 40);
		particleDensityMultiplier = Math.clamp(particleDensityMultiplier, 0.0, 1.0);
		particleCullDistance = Math.clamp(particleCullDistance, 2.0, 128.0);
		blockEntityRendererDistanceMultiplier = Math.clamp(blockEntityRendererDistanceMultiplier, 0.1, 1.0);
		adaptiveTargetFps = Math.clamp(adaptiveTargetFps, 20, 240);
		maxExplosionSmokePerTick = Math.clamp(maxExplosionSmokePerTick, 1, 200);
		maxVisibleMobs = Math.clamp(maxVisibleMobs, 10, 500);
		hudPosition = Objects.requireNonNullElse(hudPosition, HudPosition.TOP_LEFT);
		unfocusedFps = Math.clamp(unfocusedFps, 5, 120);
		graphicsProfile = GraphicsProfile.matching(this);
	}

	private static List<String> withoutNulls(List<String> list, List<String> fallback) {
		return list == null ? fallback : list.stream().filter(Objects::nonNull).toList();
	}

	public static void save() {
		try {
			Files.createDirectories(PATH.getParent());
			try (Writer writer = Files.newBufferedWriter(PATH, StandardCharsets.UTF_8)) {
				GSON.toJson(instance, writer);
			}
		} catch (IOException e) {
			BoostersMod.LOGGER.warn("Failed to save boosters.json", e);
		}
	}
}
