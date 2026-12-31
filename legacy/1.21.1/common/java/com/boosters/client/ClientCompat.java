package com.boosters.client;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

/** Small client calls whose names differ between Minecraft versions. */
final class ClientCompat {

	private ClientCompat() {
	}

	static boolean isScreenOpen(Minecraft client) {
		return client.screen != null;
	}

	/** Shows a message above the hotbar. */
	static void showMessage(Minecraft client, Component message) {
		if (client.player != null) {
			client.player.displayClientMessage(message, true);
		}
	}
}
