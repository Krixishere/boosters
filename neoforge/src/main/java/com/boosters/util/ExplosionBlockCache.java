package com.boosters.util;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * Remembers the blocks around one explosion while it is being calculated.
 *
 * <p>Vanilla casts 1352 rays per explosion plus up to 27 more per nearby primed TNT, and
 * looks the same few hundred blocks up in the world for every step of every ray. The world
 * doesn't change in between, so reading each block once gives the same result: the same
 * blocks break in the same order, with the same random numbers used.
 *
 * <p>One instance per thread is reused, since a chain reaction creates thousands of explosions.
 */
public final class ExplosionBlockCache {

	private static final ThreadLocal<ExplosionBlockCache> INSTANCE = ThreadLocal.withInitial(ExplosionBlockCache::new);

	/** Far above any vanilla explosion; beyond it the grid would get too big to clear every time. */
	private static final float MAX_RADIUS = 10.0F;
	private static final int RAYS_PER_AXIS = 16;
	private static final float STEP = 0.3F;
	private static final float POWER_LOSS_PER_STEP = 0.22500001F;

	private static final byte RESISTANCE_KNOWN = 1;
	private static final byte ABSORBS = 2;
	private static final byte EXPLODED = 4;

	private Explosion owner;
	private ServerLevel level;
	private Vec3 center = Vec3.ZERO;
	private float radius;
	private int minX;
	private int minY;
	private int minZ;
	private int size;
	private int minChunkX;
	private int minChunkZ;
	private int chunksPerAxis;

	private BlockState[] states = new BlockState[0];
	private float[] resistances = new float[0];
	private byte[] flags = new byte[0];
	private LevelChunk[] chunks = new LevelChunk[0];

	private ExplosionBlockCache() {
	}

	public static boolean supports(float radius) {
		return radius <= MAX_RADIUS;
	}

	/** Re-reads the world if the cache belongs to another explosion, e.g. one set off by this one hitting an end crystal. */
	public static ExplosionBlockCache of(Explosion explosion, ServerLevel level, Vec3 center, float radius) {
		ExplosionBlockCache cache = INSTANCE.get();
		if (cache.owner != explosion) {
			cache.reset(explosion, level, center, radius);
		}
		return cache;
	}

	public static void release() {
		ExplosionBlockCache cache = INSTANCE.get();
		cache.owner = null;
		cache.level = null;
		Arrays.fill(cache.chunks, null);
	}

	private void reset(Explosion explosion, ServerLevel level, Vec3 center, float radius) {
		owner = explosion;
		this.level = level;
		this.center = center;
		this.radius = radius;
		// Entities up to twice the radius away are hit; block rays always end sooner than that.
		int reach = Mth.ceil(radius * 2.0F) + 3;
		minX = Mth.floor(center.x) - reach;
		minY = Mth.floor(center.y) - reach;
		minZ = Mth.floor(center.z) - reach;
		size = reach * 2 + 1;
		minChunkX = minX >> 4;
		minChunkZ = minZ >> 4;
		chunksPerAxis = (size >> 4) + 2;

		int volume = size * size * size;
		if (states.length < volume) {
			states = new BlockState[volume];
			resistances = new float[volume];
			flags = new byte[volume];
		} else {
			Arrays.fill(states, 0, volume, null);
			Arrays.fill(flags, 0, volume, (byte) 0);
		}
		if (chunks.length < chunksPerAxis * chunksPerAxis) {
			chunks = new LevelChunk[chunksPerAxis * chunksPerAxis];
		} else {
			Arrays.fill(chunks, null);
		}
	}

	private int index(int x, int y, int z) {
		int dx = x - minX;
		int dy = y - minY;
		int dz = z - minZ;
		if (dx < 0 || dy < 0 || dz < 0 || dx >= size || dy >= size || dz >= size) {
			return -1;
		}
		return (dy * size + dz) * size + dx;
	}

	private BlockState state(int index, BlockPos pos) {
		if (index < 0) {
			return level.getBlockState(pos);
		}
		BlockState state = states[index];
		if (state == null) {
			state = read(pos);
			states[index] = state;
		}
		return state;
	}

	private BlockState read(BlockPos pos) {
		if (level.isOutsideBuildHeight(pos)) {
			return level.getBlockState(pos);
		}
		int chunkX = pos.getX() >> 4;
		int chunkZ = pos.getZ() >> 4;
		int slot = (chunkZ - minChunkZ) * chunksPerAxis + chunkX - minChunkX;
		LevelChunk chunk = chunks[slot];
		if (chunk == null) {
			chunk = level.getChunk(chunkX, chunkZ);
			chunks[slot] = chunk;
		}
		return chunk.getBlockState(pos);
	}

	/** Same algorithm as ServerExplosion#calculateExplodedPositions. */
	public HashSet<BlockPos> explodedPositions(ExplosionDamageCalculator calculator) {
		boolean breaksEverything = calculator.getClass() == ExplosionDamageCalculator.class;
		// A HashSet filled in vanilla's order, because its iteration order decides which drops merge where.
		HashSet<BlockPos> exploded = new HashSet<>();
		int last = RAYS_PER_AXIS - 1;

		for (int rayX = 0; rayX <= last; rayX++) {
			for (int rayY = 0; rayY <= last; rayY++) {
				for (int rayZ = 0; rayZ <= last; rayZ++) {
					if (rayX == 0 || rayX == last || rayY == 0 || rayY == last || rayZ == 0 || rayZ == last) {
						castRay(rayX, rayY, rayZ, calculator, breaksEverything, exploded);
					}
				}
			}
		}
		return exploded;
	}

	private void castRay(int rayX, int rayY, int rayZ, ExplosionDamageCalculator calculator,
			boolean breaksEverything, Set<BlockPos> exploded) {
		double dirX = rayX / 15.0F * 2.0F - 1.0F;
		double dirY = rayY / 15.0F * 2.0F - 1.0F;
		double dirZ = rayZ / 15.0F * 2.0F - 1.0F;
		double length = Math.sqrt(dirX * dirX + dirY * dirY + dirZ * dirZ);
		dirX /= length;
		dirY /= length;
		dirZ /= length;
		float power = radius * (0.7F + level.getRandom().nextFloat() * 0.6F);
		double x = center.x;
		double y = center.y;
		double z = center.z;

		while (power > 0.0F) {
			int blockX = Mth.floor(x);
			int blockY = Mth.floor(y);
			int blockZ = Mth.floor(z);
			int index = index(blockX, blockY, blockZ);
			if (index < 0) {
				return;
			}

			BlockPos pos = null;
			if ((flags[index] & RESISTANCE_KNOWN) == 0) {
				pos = new BlockPos(blockX, blockY, blockZ);
				if (!level.isInWorldBounds(pos)) {
					return;
				}
				BlockState state = state(index, pos);
				var resistance = calculator.getBlockExplosionResistance(owner, level, pos, state, state.getFluidState());
				flags[index] |= RESISTANCE_KNOWN;
				if (resistance.isPresent()) {
					flags[index] |= ABSORBS;
					resistances[index] = resistance.get();
				}
			}

			if ((flags[index] & ABSORBS) != 0) {
				power -= (resistances[index] + 0.3F) * 0.3F;
			}
			if (power > 0.0F && (flags[index] & EXPLODED) == 0) {
				if (pos == null) {
					pos = new BlockPos(blockX, blockY, blockZ);
				}
				if (breaksEverything || calculator.shouldBlockExplode(owner, level, pos, states[index], power)) {
					flags[index] |= EXPLODED;
					exploded.add(pos);
				}
			}

			x += dirX * STEP;
			y += dirY * STEP;
			z += dirZ * STEP;
			power -= POWER_LOSS_PER_STEP;
		}
	}

	/** Same algorithm as ServerExplosion#getSeenPercent. */
	public float seenPercent(Entity entity) {
		float seen = countVisible(entity);
		if (!isHarmlessToHit(entity)) {
			// Whatever happens to this entity next (a crystal exploding, a mob dying) may change blocks.
			owner = null;
		}
		return seen;
	}

	private static boolean isHarmlessToHit(Entity entity) {
		EntityType<?> type = entity.getType();
		return type == EntityTypes.TNT || type == EntityTypes.ITEM || type == EntityTypes.EXPERIENCE_ORB;
	}

	private float countVisible(Entity entity) {
		AABB box = entity.getBoundingBox();
		double stepX = 1.0 / ((box.maxX - box.minX) * 2.0 + 1.0);
		double stepY = 1.0 / ((box.maxY - box.minY) * 2.0 + 1.0);
		double stepZ = 1.0 / ((box.maxZ - box.minZ) * 2.0 + 1.0);
		if (stepX < 0.0 || stepY < 0.0 || stepZ < 0.0) {
			return 0.0F;
		}
		double offsetX = (1.0 - Math.floor(1.0 / stepX) * stepX) / 2.0;
		double offsetZ = (1.0 - Math.floor(1.0 / stepZ) * stepZ) / 2.0;

		int visible = 0;
		int total = 0;
		for (double tx = 0.0; tx <= 1.0; tx += stepX) {
			for (double ty = 0.0; ty <= 1.0; ty += stepY) {
				for (double tz = 0.0; tz <= 1.0; tz += stepZ) {
					Vec3 from = new Vec3(Mth.lerp(tx, box.minX, box.maxX) + offsetX, Mth.lerp(ty, box.minY, box.maxY),
							Mth.lerp(tz, box.minZ, box.maxZ) + offsetZ);
					if (!isBlocked(from, center, entity)) {
						visible++;
					}
					total++;
				}
			}
		}
		return (float) visible / total;
	}

	private boolean isBlocked(Vec3 from, Vec3 to, Entity entity) {
		ClipContext clip = new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, entity);
		return BlockGetter.<Boolean, ClipContext>traverseBlocks(from, to, clip, (context, pos) -> {
			BlockState state = state(index(pos.getX(), pos.getY(), pos.getZ()), pos);
			if (state.isAir()) {
				return null;
			}
			VoxelShape shape = context.getBlockShape(state, level, pos);
			return !shape.isEmpty() && shape.clip(from, to, pos) != null ? Boolean.TRUE : null;
		}, context -> Boolean.FALSE);
	}
}
