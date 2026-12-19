package com.zacmods.beyondtheborder.test;

import com.zacmods.beyondtheborder.Limits;

import org.spongepowered.asm.mixin.MixinEnvironment;

import net.minecraft.client.gui.screens.worldselection.WorldCreationUiState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.border.WorldBorder;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestDedicatedServerConnection;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestDedicatedServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerConnection;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;

/** Starts the real game, holds down W and flies a player through both walls. */
public class BorderTest implements FabricClientGameTest {
	@Override
	public void runTest(ClientGameTestContext context) {
		TestWorldSave save;

		try (TestSingleplayerContext world = context.worldBuilder()
				.adjustSettings(creator -> creator.setGameMode(WorldCreationUiState.SelectedGameMode.CREATIVE))
				.create()) {
			save = world.getWorldSave();
			TestServerContext server = world.getServer();
			TestServerConnection connection = world.getConnection();
			connection.waitForChunksRender();

			// Applies every mixin now, so one that doesn't match the game fails here by name.
			MixinEnvironment.getCurrentEnvironment().audit();

			// Both walls, in all four directions.
			flyThrough(context, server, connection, "east", 1, 0, -90);
			flyThrough(context, server, connection, "west", -1, 0, 90);
			flyThrough(context, server, connection, "south", 0, 1, 0);
			flyThrough(context, server, connection, "north", 0, -1, 180);

			// The chunk vanilla uses as its "no chunk" marker has to behave like any other.
			placeBlock(context, server, connection, 30_001_060, 30_001_060);

			// The corner of the new area: everything loads, and the edge holds.
			placeBlock(context, server, connection, Limits.EDGE - 40, Limits.EDGE - 40);
			context.takeScreenshot("new_edge");
			fly(context);
			context.getInput().lookAt(-90, 0);
			context.getInput().holdKeyFor(options -> options.keyUp, 200);
			double x = context.computeOnClient(client -> client.player.getX());
			check(x > Limits.EDGE - 5 && x <= Limits.EDGE, "Expected to stop at the new edge, but was at " + x);

			// A border someone sets on purpose still works, and setting it back to full opens it again.
			server.runCommand("worldborder set 100");
			double small = server.computeOnServer(_ -> connection.getServerLevel().getWorldBorder().getSize());
			check(small == 100, "Expected a 100 block border, but it was " + small);
			server.runCommand("worldborder set 59999968");
			checkOpen(server.computeOnServer(_ -> connection.getServerLevel().getWorldBorder()));

			placeBlock(context, server, connection, 31_000_000, 0);
		}

		// Leaving and rejoining must not pull the player back to 30,000,000.
		try (TestSingleplayerContext world = save.open()) {
			world.getConnection().waitForChunksRender();
			double x = context.computeOnClient(client -> client.player.getX());
			check(x > 30_999_900, "Rejoining moved the player to " + x);
			checkOpen(context.computeOnClient(client -> client.level.getWorldBorder()));
		}

		// Dedicated servers read their limit from server.properties instead.
		try (TestDedicatedServerContext server = context.worldBuilder().createServer();
				TestDedicatedServerConnection connection = server.connect()) {
			connection.waitForChunksRender();
			checkOpen(context.computeOnClient(client -> client.level.getWorldBorder()));
			server.runCommand("gamemode creative @a");
			flyThrough(context, server, connection, "server_east", 1, 0, -90);
		}

		System.out.println("BORDER-TEST PASSED");
	}

	private static void flyThrough(ClientGameTestContext context, TestServerContext server,
			TestServerConnection connection, String name, int dirX, int dirZ, int yaw) {
		teleport(context, server, connection, dirX * 29_999_960, dirZ * 29_999_960, yaw);
		fly(context);
		context.getInput().holdKey(options -> options.keyUp);

		try {
			context.waitFor(client -> distance(client.player, dirX, dirZ) > 30_000_030, 600);
		} finally {
			context.getInput().releaseKey(options -> options.keyUp);
			System.out.println("BORDER-TEST " + name + " reached "
					+ context.computeOnClient(client -> distance(client.player, dirX, dirZ)));
		}

		// The server has to agree, otherwise the player is only past the wall on their own screen.
		context.waitTicks(20);
		double onServer = server.computeOnServer(_ -> distance(connection.getServerPlayer(), dirX, dirZ));
		check(onServer > 30_000_030, name + ": the server thinks the player is at " + onServer);
		context.takeScreenshot("past_" + name);
	}

	private static void placeBlock(ClientGameTestContext context, TestServerContext server,
			TestServerConnection connection, int x, int z) {
		teleport(context, server, connection, x, z, 0);
		BlockPos pos = new BlockPos(x + 3, 151, z + 3);
		server.runCommand("setblock %d %d %d minecraft:gold_block".formatted(pos.getX(), pos.getY(), pos.getZ()));
		context.waitFor(client -> client.level.getBlockState(pos).is(Blocks.GOLD_BLOCK));
	}

	private static void teleport(ClientGameTestContext context, TestServerContext server,
			TestServerConnection connection, int x, int z, int yaw) {
		// Vanilla's /tp refuses anything past 30,000,000.
		server.runCommand("tp @a %d.5 150 %d.5 %d 0".formatted(x, z, yaw));
		context.waitFor(client -> Math.abs(client.player.getX() - x) < 2 && Math.abs(client.player.getZ() - z) < 2);
		fly(context);
		connection.waitForChunksRender();
	}

	private static void fly(ClientGameTestContext context) {
		context.runOnClient(client -> {
			client.player.getAbilities().flying = true;
			client.player.onUpdateAbilities();
		});
	}

	private static double distance(Player player, int dirX, int dirZ) {
		return player.getX() * dirX + player.getZ() * dirZ;
	}

	private static void checkOpen(WorldBorder border) {
		check(border.getSize() == Limits.FULL_SIZE, "The border is still " + border.getSize() + " wide");
	}

	private static void check(boolean ok, String message) {
		if (!ok) {
			throw new AssertionError(message);
		}
	}
}
