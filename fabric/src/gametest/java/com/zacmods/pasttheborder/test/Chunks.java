package com.zacmods.pasttheborder.test;

/** Waits for the world around the player to show. Fabric API changed how, so see Compat. */
public interface Chunks extends AutoCloseable {
	void waitForChunksRender();

	@Override
	default void close() {
	}
}
