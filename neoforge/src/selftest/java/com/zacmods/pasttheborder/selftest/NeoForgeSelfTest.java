package com.zacmods.pasttheborder.selftest;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

/** Only in the GitHub workflow's test server, never in the released jar. */
@EventBusSubscriber(modid = "pasttheborder")
public final class NeoForgeSelfTest {
	private NeoForgeSelfTest() {
	}

	@SubscribeEvent
	public static void onServerStarted(ServerStartedEvent event) {
		if (SelfTest.isEnabled()) {
			SelfTest.run(event.getServer());
		}
	}
}
