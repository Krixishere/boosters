package com.boosters.client.mixin;

import com.boosters.client.PerformanceHud;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundSetTimePacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Feeds the server's game time to the tick rate estimate. */
@Mixin(ClientPacketListener.class)
public abstract class ServerTimeMixin {

	@Inject(method = "handleSetTime", at = @At("TAIL"))
	private void boosters$measureTickRate(ClientboundSetTimePacket packet, CallbackInfo ci) {
		PerformanceHud.onServerTime(packet.gameTime());
	}
}
