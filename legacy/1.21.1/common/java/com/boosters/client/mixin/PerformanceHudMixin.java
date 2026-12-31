package com.boosters.client.mixin;

import com.boosters.client.PerformanceHud;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

/** Draws the FPS and server lag counter. Hidden with F1, and with F3 open since that shows the same. */
@Mixin(Gui.class)
public abstract class PerformanceHudMixin {

	@Shadow
	@Final
	private Minecraft minecraft;

	@Inject(method = "render", at = @At("TAIL"))
	private void boosters$drawCounter(CallbackInfo ci, @Local(argsOnly = true) GuiGraphics graphics) {
		if (minecraft.options.hideGui || !PerformanceHud.isVisible(minecraft) || minecraft.getDebugOverlay().showDebugScreen()) {
			return;
		}
		List<String> lines = PerformanceHud.lines(minecraft);
		for (int i = 0; i < lines.size(); i++) {
			String line = lines.get(i);
			graphics.drawString(minecraft.font, line, PerformanceHud.x(graphics.guiWidth(), minecraft.font.width(line)),
					PerformanceHud.y(graphics.guiHeight(), i, lines.size()), PerformanceHud.COLOR);
		}
	}
}
