package com.boosters;

import com.boosters.client.BoostersClientTick;
import com.boosters.client.BoostersConfigScreen;
import com.boosters.client.BoostersDebugEntry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.core.registries.ClientRegistries;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.registries.RegisterEvent;

// This class will not load on dedicated servers.
@Mod(value = BoostersMod.MODID, dist = Dist.CLIENT)
public class BoostersModClient {

	public BoostersModClient(IEventBus modEventBus, ModContainer container) {
		container.registerExtensionPoint(IConfigScreenFactory.class,
				(c, parent) -> BoostersConfigScreen.build(parent));
		modEventBus.addListener(BoostersModClient::onRegisterKeyMappings);
		modEventBus.addListener(BoostersModClient::onRegister);
		NeoForge.EVENT_BUS.addListener(ClientTickEvent.Post.class,
				event -> BoostersClientTick.onClientTick(Minecraft.getInstance()));
	}

	private static void onRegisterKeyMappings(RegisterKeyMappingsEvent event) {
		event.register(BoostersClientTick.OPEN_CONFIG);
		event.register(BoostersClientTick.TOGGLE);
	}

	private static void onRegister(RegisterEvent event) {
		event.register(ClientRegistries.DEBUG_SCREEN_ENTRY,
				helper -> helper.register(BoostersDebugEntry.KEY, new BoostersDebugEntry()));
	}
}
