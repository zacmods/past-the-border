package com.zacmods.pasttheborder.test;

import net.fabricmc.fabric.api.client.gametest.v1.context.TestClientLevelContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestDedicatedServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerConnection;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

/** Fabric API's test helpers as they were in Minecraft 26.1. */
final class Compat {
	private Compat() {
	}

	static Chunks chunks(TestSingleplayerContext world) {
		TestClientLevelContext level = world.getClientLevel();
		return level::waitForChunksRender;
	}

	static Chunks connect(TestDedicatedServerContext server) {
		TestServerConnection connection = server.connect();
		return new Chunks() {
			@Override
			public void waitForChunksRender() {
				connection.getClientLevel().waitForChunksRender();
			}

			@Override
			public void close() {
				connection.close();
			}
		};
	}
}
