package com.boosters;

import java.util.concurrent.atomic.LongAdder;

/**
 * Live counters incremented by the throttling/culling mixins, snapshotted once per
 * second into "per second" rates for display on the F3 screen. Shared between the main
 * and client source sets since, in singleplayer, both run in the same JVM (integrated
 * server) - this does not reflect a remote dedicated server.
 *
 * <p>Items and block entities tick on both the server and the client thread, so these
 * need {@link LongAdder}: it stays cheap under contention and doesn't lose increments.
 */
public final class BoostersStats {
	private BoostersStats() {
	}

	private static final LongAdder aiStepsSkipped = new LongAdder();
	private static final LongAdder blockEntityTicksSkipped = new LongAdder();
	private static final LongAdder itemTicksSkipped = new LongAdder();
	private static final LongAdder entitiesCulled = new LongAdder();
	private static final LongAdder particlesDropped = new LongAdder();
	private static final LongAdder hiddenBehindBlocks = new LongAdder();
	private static final LongAdder explosionsOptimized = new LongAdder();

	private static volatile long aiStepsSkippedPerSecond;
	private static volatile long blockEntityTicksSkippedPerSecond;
	private static volatile long itemTicksSkippedPerSecond;
	private static volatile long entitiesCulledPerSecond;
	private static volatile long particlesDroppedPerSecond;
	private static volatile long hiddenBehindBlocksPerSecond;
	private static volatile long explosionsOptimizedPerSecond;

	public static void incrementAiStepsSkipped() {
		aiStepsSkipped.increment();
	}

	public static void incrementBlockEntityTicksSkipped() {
		blockEntityTicksSkipped.increment();
	}

	public static void incrementItemTicksSkipped() {
		itemTicksSkipped.increment();
	}

	public static void incrementEntitiesCulled() {
		entitiesCulled.increment();
	}

	public static void incrementParticlesDropped() {
		particlesDropped.increment();
	}

	public static void incrementHiddenBehindBlocks() {
		hiddenBehindBlocks.increment();
	}

	public static void incrementExplosionsOptimized() {
		explosionsOptimized.increment();
	}

	public static void snapshotAndReset() {
		aiStepsSkippedPerSecond = aiStepsSkipped.sumThenReset();
		blockEntityTicksSkippedPerSecond = blockEntityTicksSkipped.sumThenReset();
		itemTicksSkippedPerSecond = itemTicksSkipped.sumThenReset();
		entitiesCulledPerSecond = entitiesCulled.sumThenReset();
		particlesDroppedPerSecond = particlesDropped.sumThenReset();
		hiddenBehindBlocksPerSecond = hiddenBehindBlocks.sumThenReset();
		explosionsOptimizedPerSecond = explosionsOptimized.sumThenReset();
	}

	public static long aiStepsSkippedPerSecond() {
		return aiStepsSkippedPerSecond;
	}

	public static long blockEntityTicksSkippedPerSecond() {
		return blockEntityTicksSkippedPerSecond;
	}

	public static long itemTicksSkippedPerSecond() {
		return itemTicksSkippedPerSecond;
	}

	public static long entitiesCulledPerSecond() {
		return entitiesCulledPerSecond;
	}

	public static long particlesDroppedPerSecond() {
		return particlesDroppedPerSecond;
	}

	public static long hiddenBehindBlocksPerSecond() {
		return hiddenBehindBlocksPerSecond;
	}

	public static long explosionsOptimizedPerSecond() {
		return explosionsOptimizedPerSecond;
	}
}
