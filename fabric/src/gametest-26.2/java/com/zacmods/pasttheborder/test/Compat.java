package com.zacmods.pasttheborder.test;

import net.fabricmc.fabric.api.client.gametest.v1.context.TestDedicatedServerConnection;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestDedicatedServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerConnection;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

/** Fabric API's test helpers from Minecraft 26.2 on. */
final class Compat {
	private Compat() {
	}

	static Chunks chunks(TestSingleplayerContext world) {
		TestServerConnection connection = world.getConnection();
		return connection::waitForChunksRender;
	}

	static Chunks connect(TestDedicatedServerContext server) {
		TestDedicatedServerConnection connection = server.connect();
		return new Chunks() {
			@Override
			public void waitForChunksRender() {
				connection.waitForChunksRender();
			}

			@Override
			public void close() {
				connection.close();
			}
		};
	}
}
