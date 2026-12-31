package com.boosters.client.mixin;

import com.boosters.BoostersConfig;
import com.boosters.client.BoostersDebugText;
import net.minecraft.client.gui.components.DebugScreenOverlay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

/** Adds the Boosters lines to the left side of the F3 screen. */
@Mixin(DebugScreenOverlay.class)
public abstract class DebugTextMixin {

	@Inject(method = "getGameInformation", at = @At("RETURN"))
	private void boosters$addStatus(CallbackInfoReturnable<List<String>> cir) {
		if (BoostersConfig.get().showF3Status) {
			BoostersDebugText.append(cir.getReturnValue());
		}
	}
}
