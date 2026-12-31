package com.boosters.client.mixin;

import com.boosters.client.AnimationCategory;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.SpriteTicker;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SpriteContents.class)
public abstract class SpriteContentsMixin {

	@Shadow
	public abstract Identifier name();

	@Inject(method = "createTicker", at = @At("RETURN"))
	private void boosters$tagAnimation(CallbackInfoReturnable<SpriteTicker> cir) {
		if (cir.getReturnValue() instanceof AnimationCategory.Holder holder) {
			holder.boosters$setCategory(AnimationCategory.of(name()));
		}
	}
}
