package com.zacmods.beyondtheborder.mixin;

import com.zacmods.beyondtheborder.Limits;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import net.minecraft.server.MinecraftServer;

/**
 * Raises the cap on the world border in every dimension. A dedicated server with a smaller
 * max-world-size in server.properties keeps it.
 */
@Mixin(MinecraftServer.class)
public abstract class MinecraftServerMixin {
	@ModifyArg(
			method = "createLevels",
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/world/level/border/WorldBorder;setAbsoluteMaxSize(I)V"
			)
	)
	private int beyondtheborder$raiseCap(int maxSize) {
		return maxSize >= Limits.VANILLA_EDGE ? Limits.EDGE : maxSize;
	}
}
