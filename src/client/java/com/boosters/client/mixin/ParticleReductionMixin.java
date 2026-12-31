package com.boosters.client.mixin;

import com.boosters.BoostersConfig;
import com.boosters.BoostersStats;
import com.boosters.client.AdaptiveDistance;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.ParticleOptions;
import org.spongepowered.asm.mixin.Mixin;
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
 * are left alone here too, since they tell the player something.
 */
@Mixin(ClientLevel.class)
public abstract class ParticleReductionMixin {

	@Inject(method = "doAddParticle", at = @At("HEAD"), cancellable = true)
	private void boosters$reduceParticles(ParticleOptions particle, boolean overrideLimiter, boolean alwaysShowParticles,
			double x, double y, double z, double xd, double yd, double zd, CallbackInfo ci) {
		BoostersConfig config = BoostersConfig.get();
		if (overrideLimiter || !config.enabled || !config.enableParticleReduction) {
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
}
