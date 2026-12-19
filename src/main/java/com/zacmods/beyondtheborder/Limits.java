package com.zacmods.beyondtheborder;

import net.minecraft.world.level.border.WorldBorder;

/**
 * Every distance the mod uses, in one place.
 *
 * <p>Vanilla stops you twice: the world border at 29,999,984, then an invisible wall at 29,999,999
 * that isn't part of the border at all. The game squeezes a block position into 26 bits per
 * horizontal axis, so block 33,554,432 is stored as the same number as block -33,554,432. Light,
 * block updates and entity lookups all rely on that number, so the mod stops a little short of it.
 */
public final class Limits {
	/** The widest world border vanilla allows, measured from the middle. */
	public static final int VANILLA_EDGE = 29_999_984;

	/** The same border measured side to side. A border this wide means "nobody set one". */
	public static final double VANILLA_FULL_SIZE = VANILLA_EDGE * 2.0;

	/** The new edge. Leaves 4,432 blocks (277 chunks) of slack before positions stop being unique. */
	public static final int EDGE = 33_550_000;

	public static final double FULL_SIZE = EDGE * 2.0;

	/** Replaces the 30,000,000 checks. One chunk past the edge, the same gap vanilla has. */
	public static final int WALL = EDGE + 16;

	/** Replaces the invisible wall at 29,999,999. */
	public static final double PLAYER_WALL = WALL - 1.0;

	/** Replaces the 30,000,512 limit applied to saved entities. */
	public static final double ENTITY_WALL = WALL + 512.0;

	/** Furthest chunk that may load: the edge, plus room for view distance and world generation. */
	public static final int MAX_CHUNK = EDGE / 16 + 96;

	/**
	 * Vanilla marks "no chunk" with chunk 1,875,066, which is about 30,001,056 blocks out and is now
	 * a real place. This one is past MAX_CHUNK, so nothing can ever be there.
	 */
	public static final int NO_CHUNK = 2_097_150;

	private Limits() {
	}

	/** True when this border was opened up by the mod. Clients learn it from the server. */
	public static boolean isOpen(WorldBorder border) {
		return border.getAbsoluteMaxSize() > VANILLA_EDGE;
	}

	/** Opens a full-size border and leaves deliberately smaller ones alone. */
	public static double openSize(double size) {
		return size >= VANILLA_FULL_SIZE ? FULL_SIZE : size;
	}
}
