package com.zacmods.beyondtheborder.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.zacmods.beyondtheborder.Limits;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import net.minecraft.world.level.ChunkPos;

@Mixin(ChunkPos.class)
public abstract class ChunkPosMixin {
	/** Moves the "no chunk" marker off what is now a real chunk. */
	@ModifyExpressionValue(method = "<clinit>", at = @At(value = "CONSTANT", args = "intValue=1875066"))
	private static int beyondtheborder$moveNoChunkMarker(int value) {
		return Limits.NO_CHUNK;
	}

	/** Makes sure every chunk up to the new edge may load. */
	@ModifyReturnValue(method = "isValid(II)Z", at = @At("RETURN"))
	private static boolean beyondtheborder$allowFarChunks(boolean valid, int x, int z) {
		return valid || x >= -Limits.MAX_CHUNK && x <= Limits.MAX_CHUNK
				&& z >= -Limits.MAX_CHUNK && z <= Limits.MAX_CHUNK;
	}
}
