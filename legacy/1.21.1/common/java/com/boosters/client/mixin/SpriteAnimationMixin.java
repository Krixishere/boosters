package com.boosters.client.mixin;

import com.boosters.client.AnimationCategory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Freezes switched-off block animations on their current frame, which skips their texture uploads. */
@Mixin(targets = "net.minecraft.client.renderer.texture.SpriteContents$Ticker")
public abstract class SpriteAnimationMixin implements AnimationCategory.Holder {

	@Unique
	private AnimationCategory boosters$category = AnimationCategory.ALWAYS;

	@Override
	public void boosters$setCategory(AnimationCategory category) {
		boosters$category = category;
	}

	@Inject(method = "tickAndUpload", at = @At("HEAD"), cancellable = true)
	private void boosters$pause(CallbackInfo ci) {
		if (boosters$category.isPaused()) {
			ci.cancel();
		}
	}
}
