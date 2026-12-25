package com.zacmods.pasttheborder.selftest;

import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Only in the GitHub workflow's test server, never in the released jar. */
@Mod.EventBusSubscriber(modid = "pasttheborder", bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ForgeSelfTest {
	private ForgeSelfTest() {
	}

	@SubscribeEvent
	public static void onServerStarted(ServerStartedEvent event) {
		if (SelfTest.isEnabled()) {
			SelfTest.run(event.getServer());
		}
	}
}
