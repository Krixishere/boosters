package com.boosters.client.mixin;

import com.boosters.client.AnimationCategory;
import net.minecraft.client.renderer.texture.SpriteContents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Freezes switched-off block animations on their current frame, which skips their texture uploads. */
@Mixin(SpriteContents.AnimationState.class)
public abstract class SpriteAnimationMixin implements AnimationCategory.Holder {

	@Unique
	private AnimationCategory boosters$category = AnimationCategory.ALWAYS;

	/** Ticking starts after the first frame was uploaded for every mip level; pausing sooner would leave it blank. */
	@Unique
	private boolean boosters$firstFrameUploaded;

	@Override
	public void boosters$setCategory(AnimationCategory category) {
		boosters$category = category;
	}

	@Inject(method = "tick", at = @At("HEAD"), cancellable = true)
	private void boosters$pauseTick(CallbackInfo ci) {
		boosters$firstFrameUploaded = true;
		if (boosters$category.isPaused()) {
			ci.cancel();
		}
	}

	@Inject(method = "needsToDraw", at = @At("HEAD"), cancellable = true)
	private void boosters$skipPausedUpload(CallbackInfoReturnable<Boolean> cir) {
		if (boosters$isFrozen()) {
			cir.setReturnValue(false);
		}
	}

	@Inject(method = "drawToAtlas", at = @At("HEAD"), cancellable = true)
	private void boosters$skipPausedDraw(CallbackInfo ci) {
		if (boosters$isFrozen()) {
			ci.cancel();
		}
	}

	@Unique
	private boolean boosters$isFrozen() {
		return boosters$firstFrameUploaded && boosters$category.isPaused();
	}
}
