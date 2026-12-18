package com.zacmods.pasttheborder.mixin;

import com.zacmods.pasttheborder.Limits;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

/** Lets blocks be placed, and commands such as /tp and /summon work, past 30,000,000. */
@Mixin(Level.class)
public abstract class LevelMixin {
	@Inject(method = "isInWorldBoundsHorizontal", at = @At("HEAD"), cancellable = true)
	private static void pasttheborder$widenBounds(BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
		cir.setReturnValue(pos.getX() >= -Limits.WALL && pos.getX() < Limits.WALL
				&& pos.getZ() >= -Limits.WALL && pos.getZ() < Limits.WALL);
	}
}
