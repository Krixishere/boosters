package com.boosters.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.core.Registry;

public class BoostersModClient implements ClientModInitializer {

	@Override
	public void onInitializeClient() {
		KeyMappingHelper.registerKeyMapping(BoostersClientTick.OPEN_CONFIG);
		KeyMappingHelper.registerKeyMapping(BoostersClientTick.TOGGLE);
		Registry.register(BuiltInClientRegistries.DEBUG_SCREEN_ENTRY, BoostersDebugEntry.KEY, new BoostersDebugEntry());
		ClientTickEvents.END_CLIENT_TICK.register(BoostersClientTick::onClientTick);
	}
}
