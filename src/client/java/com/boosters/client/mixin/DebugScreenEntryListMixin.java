package com.boosters.client.mixin;

import com.boosters.client.BoostersDebugEntry;
import net.minecraft.client.gui.components.debug.DebugScreenEntry;
import net.minecraft.client.gui.components.debug.DebugScreenEntryList;
import net.minecraft.client.gui.components.debug.DebugScreenEntryStatus;
import net.minecraft.resources.ResourceKey;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Map;

/**
 * Vanilla treats debug entries missing from the active profile as "never shown", which would
 * hide ours until enabled by hand. Shown with F3 unless the player picked something else in
 * the debug options screen.
 */
@Mixin(DebugScreenEntryList.class)
public abstract class DebugScreenEntryListMixin {

	@Shadow
	@Final
	private Map<ResourceKey<DebugScreenEntry>, DebugScreenEntryStatus> allStatuses;

	@Inject(method = "rebuildCurrentList", at = @At("HEAD"))
	private void boosters$showByDefault(CallbackInfo ci) {
		allStatuses.putIfAbsent(BoostersDebugEntry.KEY, DebugScreenEntryStatus.IN_OVERLAY);
	}
}
