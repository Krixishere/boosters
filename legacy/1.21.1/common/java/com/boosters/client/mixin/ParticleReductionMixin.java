package com.boosters.client.mixin;

import com.boosters.BoostersConfig;
import com.boosters.BoostersStats;
import com.boosters.client.AdaptiveDistance;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Drops a fraction of particle spawns (density multiplier) and skips particles spawned far
 * from the camera entirely.
 *
 * <p>Hooks the level rather than ParticleEngine#createParticle: firework explosions call that
 * directly and use the result without a null check, so returning null there crashes the game.
 * Particles vanilla forces past its own limiter (explosions, sonic booms, signal smoke, ...)
 * are left alone here too, since they tell the player something. The one exception is the
 * smoke of mass explosions: each cloud adds dozens of large particles, so past a per-tick
 * limit more of them only hide the ones already there.
 */
@Mixin(LevelRenderer.class)
public abstract class ParticleReductionMixin {

	@Shadow
	private ClientLevel level;

	@Unique
	private long boosters$smokeTick;

	@Unique
	private int boosters$smokeThisTick;

	@Inject(method = "addParticle(Lnet/minecraft/core/particles/ParticleOptions;ZZDDDDDD)V", at = @At("HEAD"), cancellable = true)
	private void boosters$reduceParticles(ParticleOptions particle, boolean overrideLimiter, boolean alwaysShowParticles,
			double x, double y, double z, double xd, double yd, double zd, CallbackInfo ci) {
		BoostersConfig config = BoostersConfig.get();
		if (!config.enabled) {
			return;
		}
		if (boosters$isExcessSmoke(particle, config) || !config.showWeather && particle.getType() == ParticleTypes.RAIN) {
			BoostersStats.incrementParticlesDropped();
			ci.cancel();
			return;
		}
		if (overrideLimiter || !config.enableParticleReduction) {
			return;
		}

		double cullDistance = config.particleCullDistance * AdaptiveDistance.multiplier();
		double distanceSq = Minecraft.getInstance().gameRenderer.mainCamera().position().distanceToSqr(x, y, z);
		if (distanceSq > cullDistance * cullDistance
				|| ThreadLocalRandom.current().nextDouble() >= config.particleDensityMultiplier) {
			BoostersStats.incrementParticlesDropped();
			ci.cancel();
		}
	}

	@Unique
	private boolean boosters$isExcessSmoke(ParticleOptions particle, BoostersConfig config) {
		if (!config.limitExplosionSmoke || particle.getType() != ParticleTypes.EXPLOSION_EMITTER) {
			return false;
		}
		long tick = level.getGameTime();
		if (tick != boosters$smokeTick) {
			boosters$smokeTick = tick;
			boosters$smokeThisTick = 0;
		}
		return ++boosters$smokeThisTick > config.maxExplosionSmokePerTick;
	}
}
