package com.boosters.client;

import com.boosters.BoostersConfig;
import com.boosters.compat.ModCompat;
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Finds entities and block entities that are completely behind solid blocks.
 *
 * <p>Vanilla already skips chunk sections that are behind the camera or walled off, but draws
 * every entity and chest inside a section as long as any part of that section can be seen.
 *
 * <p>Rays go from the camera to points at most half a block apart all over the bounding box, so
 * only a sliver seen through a narrow gap can be missed. Something hidden is checked again every
 * tick; something visible only every few ticks, because drawing it too long doesn't harm.
 */
public final class OcclusionCulling {

	private static final int VISIBLE_RECHECK_TICKS = 5;
	private static final int CLEANUP_TICKS = 600;
	private static final double MAX_DISTANCE = 128.0;
	/** Blocks looked up per tick at most. Whatever is left over is simply drawn. */
	private static final int BLOCK_BUDGET = 250_000;
	private static final double RAY_SPACING = 0.5;
	private static final int BLOCK_CACHE_SIZE = 1 << 14;

	/** Values are the tick a result expires, negative when hidden. */
	private static final Long2IntOpenHashMap entities = new Long2IntOpenHashMap();
	private static final Long2IntOpenHashMap blockEntities = new Long2IntOpenHashMap();
	private static final BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

	/** Rays share most of their blocks, so each one is remembered until the next tick. */
	private static final long[] cachedPositions = new long[BLOCK_CACHE_SIZE];
	private static final int[] cachedTicks = new int[BLOCK_CACHE_SIZE];
	private static final boolean[] cachedSolid = new boolean[BLOCK_CACHE_SIZE];

	private static ClientLevel level;
	private static int tick = 1;
	private static int budget;

	private OcclusionCulling() {
	}

	public static boolean isActive(BoostersConfig config) {
		return config.enabled && config.enableOcclusionCulling && !ModCompat.shouldDeferOcclusionCulling();
	}

	public static void tick(Minecraft client) {
		tick++;
		budget = BLOCK_BUDGET;
		if (level != client.level || tick % CLEANUP_TICKS == 0) {
			level = client.level;
			entities.clear();
			blockEntities.clear();
		}
	}

	public static boolean isEntityHidden(int id, AABB box) {
		return isHidden(entities, id, box);
	}

	public static boolean isBlockEntityHidden(BlockPos pos, AABB box) {
		return isHidden(blockEntities, pos.asLong(), box);
	}

	private static boolean isHidden(Long2IntOpenHashMap results, long key, AABB box) {
		int known = results.get(key);
		if (Math.abs(known) > tick) {
			return known < 0;
		}
		if (level == null || budget <= 0) {
			return false;
		}
		boolean hidden = isBehindBlocks(Minecraft.getInstance().gameRenderer.mainCamera().position(), box);
		results.put(key, hidden ? -(tick + 1) : tick + VISIBLE_RECHECK_TICKS);
		return hidden;
	}

	private static boolean isBehindBlocks(Vec3 camera, AABB box) {
		if (box.contains(camera) || box.distanceToSqr(camera) > MAX_DISTANCE * MAX_DISTANCE
				|| isSolid(Mth.floor(camera.x), Mth.floor(camera.y), Mth.floor(camera.z))) {
			return false;
		}
		int stepsX = Math.max(1, Mth.ceil(box.getXsize() / RAY_SPACING));
		int stepsY = Math.max(1, Mth.ceil(box.getYsize() / RAY_SPACING));
		int stepsZ = Math.max(1, Mth.ceil(box.getZsize() / RAY_SPACING));
		// Top first: that's what usually sticks out over a wall.
		for (int y = stepsY; y >= 0; y--) {
			for (int x = 0; x <= stepsX; x++) {
				for (int z = 0; z <= stepsZ; z++) {
					if (budget <= 0 || reaches(camera, Mth.lerp((double) x / stepsX, box.minX, box.maxX),
							Mth.lerp((double) y / stepsY, box.minY, box.maxY),
							Mth.lerp((double) z / stepsZ, box.minZ, box.maxZ))) {
						return false;
					}
				}
			}
		}
		return true;
	}

	/** Walks through every block between the camera and the point. */
	private static boolean reaches(Vec3 camera, double toX, double toY, double toZ) {
		double dx = toX - camera.x;
		double dy = toY - camera.y;
		double dz = toZ - camera.z;
		int x = Mth.floor(camera.x);
		int y = Mth.floor(camera.y);
		int z = Mth.floor(camera.z);
		int stepX = dx > 0.0 ? 1 : -1;
		int stepY = dy > 0.0 ? 1 : -1;
		int stepZ = dz > 0.0 ? 1 : -1;
		double deltaX = Math.abs(1.0 / dx);
		double deltaY = Math.abs(1.0 / dy);
		double deltaZ = Math.abs(1.0 / dz);
		double nextX = dx == 0.0 ? Double.MAX_VALUE : (dx > 0.0 ? x + 1 - camera.x : camera.x - x) * deltaX;
		double nextY = dy == 0.0 ? Double.MAX_VALUE : (dy > 0.0 ? y + 1 - camera.y : camera.y - y) * deltaY;
		double nextZ = dz == 0.0 ? Double.MAX_VALUE : (dz > 0.0 ? z + 1 - camera.z : camera.z - z) * deltaZ;

		while (true) {
			if (nextX <= nextY && nextX <= nextZ) {
				if (nextX > 1.0) {
					return true;
				}
				x += stepX;
				nextX += deltaX;
			} else if (nextY <= nextZ) {
				if (nextY > 1.0) {
					return true;
				}
				y += stepY;
				nextY += deltaY;
			} else {
				if (nextZ > 1.0) {
					return true;
				}
				z += stepZ;
				nextZ += deltaZ;
			}
			if (isSolid(x, y, z)) {
				return false;
			}
		}
	}

	private static boolean isSolid(int x, int y, int z) {
		budget--;
		long position = BlockPos.asLong(x, y, z);
		int slot = (x * 31 + z) * 31 + y & BLOCK_CACHE_SIZE - 1;
		if (cachedTicks[slot] != tick || cachedPositions[slot] != position) {
			cachedTicks[slot] = tick;
			cachedPositions[slot] = position;
			cachedSolid[slot] = level.getBlockState(cursor.set(x, y, z)).isSolidRender();
		}
		return cachedSolid[slot];
	}
}
