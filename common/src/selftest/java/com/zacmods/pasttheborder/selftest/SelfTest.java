package com.zacmods.pasttheborder.selftest;

import java.util.ArrayList;
import java.util.List;

import com.zacmods.pasttheborder.Limits;

import org.spongepowered.asm.mixin.MixinEnvironment;

import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.border.WorldBorder;

/**
 * A quick check that every mixin applies under NeoForge and Forge, run by the GitHub workflow on a
 * dedicated server. The Fabric build has a fuller test that flies a player through both walls.
 * None of this is in the released jars.
 */
public final class SelfTest {
	/** Every class the mod changes. Loading one whose mixin no longer fits fails here by name. */
	private static final List<String> TARGETS = List.of(
			"net.minecraft.world.level.ChunkPos",
			"net.minecraft.world.entity.Entity",
			"net.minecraft.server.commands.ForceLoadCommand",
			"net.minecraft.world.level.Level",
			"net.minecraft.world.level.LevelReader",
			"net.minecraft.server.MinecraftServer",
			"net.minecraft.world.entity.player.Player",
			"net.minecraft.server.network.ServerGamePacketListenerImpl",
			"net.minecraft.world.level.border.WorldBorder");

	private SelfTest() {
	}

	public static boolean isEnabled() {
		return "true".equals(System.getenv("PASTTHEBORDER_SELFTEST"));
	}

	public static void run(MinecraftServer server) {
		List<String> failures = new ArrayList<>();

		for (String target : TARGETS) {
			try {
				Class.forName(target, true, SelfTest.class.getClassLoader());
			} catch (Throwable e) {
				failures.add("could not load " + target + ": " + e);
			}
		}

		try {
			MixinEnvironment.getCurrentEnvironment().audit();
		} catch (Throwable e) {
			failures.add("mixin audit: " + e);
		}

		try {
			check(server, failures);
		} catch (Throwable e) {
			failures.add("unexpected error: " + e);
			e.printStackTrace();
		}

		if (failures.isEmpty()) {
			System.out.println("PTB-SELFTEST PASSED");
		} else {
			for (String failure : failures) {
				System.out.println("PTB-SELFTEST FAILED: " + failure);
			}
		}

		server.halt(false);
	}

	private static void check(MinecraftServer server, List<String> failures) {
		ServerLevel level = server.overworld();

		// The first wall: the world border.
		WorldBorder border = level.getWorldBorder();
		expect(failures, border.getAbsoluteMaxSize() == Limits.EDGE, "border cap is " + border.getAbsoluteMaxSize());
		expect(failures, border.getSize() == Limits.FULL_SIZE, "border is " + border.getSize() + " wide");

		// Blocks may go past 30,000,000, and not past the new edge.
		BlockPos far = new BlockPos(31_000_000, 100, -31_000_000);
		expect(failures, level.isInWorldBounds(far), far + " is outside the world");
		expect(failures, !level.isInWorldBounds(new BlockPos(Limits.WALL + 10, 100, 0)), "the new edge is open");

		// /forceload reaches the new area, the chunk there loads, and /setblock works in it.
		run(server, "forceload add 31000000 -31000000");
		expect(failures, !level.getForceLoadedChunks().isEmpty(), "/forceload refused the new area");
		level.getChunk(far.getX() >> 4, far.getZ() >> 4);
		run(server, "setblock 31000000 100 -31000000 minecraft:gold_block");
		expect(failures, level.getBlockState(far).is(Blocks.GOLD_BLOCK), "/setblock did nothing at " + far);

		// Entities keep positions past 30,000,000.
		ArmorStand stand = new ArmorStand(level, 0, 100, 0);
		stand.absSnapTo(31_000_000.5, 100, -31_000_000.5);
		expect(failures, stand.getX() > 30_999_999, "an entity was pulled back to x " + stand.getX());

		run(server, "forceload remove all");
	}

	private static void run(MinecraftServer server, String command) {
		server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), command);
	}

	private static void expect(List<String> failures, boolean ok, String message) {
		if (!ok) {
			failures.add(message);
		}
	}
}
