package com.zacmods.beyondtheborder.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;

/** Vanilla reports full brightness past 30,000,000, which would stop monsters spawning there. */
@Mixin(LevelReader.class)
public interface LevelReaderMixin {
	/**
	 * @author ZacMods
	 * @reason Always use the real light level instead of 15 outside the vanilla world.
	 */
	@Overwrite
	default int getMaxLocalRawBrightness(BlockPos pos, int skyDarken) {
		return ((LevelReader) this).getRawBrightness(pos, skyDarken);
	}
}
