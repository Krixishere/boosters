package com.boosters.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;

public class BoostersModClient implements ClientModInitializer {

	@Override
	public void onInitializeClient() {
		KeyBindingHelper.registerKeyBinding(BoostersClientTick.OPEN_CONFIG);
		KeyBindingHelper.registerKeyBinding(BoostersClientTick.TOGGLE);
		ClientTickEvents.END_CLIENT_TICK.register(BoostersClientTick::onClientTick);
	}
}
