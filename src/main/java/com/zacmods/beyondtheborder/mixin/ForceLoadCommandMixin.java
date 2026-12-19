package com.zacmods.beyondtheborder.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.zacmods.beyondtheborder.Limits;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import net.minecraft.server.commands.ForceLoadCommand;

/** Lets /forceload reach the new area. */
@Mixin(ForceLoadCommand.class)
public abstract class ForceLoadCommandMixin {
	@ModifyExpressionValue(method = "changeForceLoad", at = @At(value = "CONSTANT", args = "intValue=-30000000"))
	private static int beyondtheborder$widenMin(int limit) {
		return -Limits.WALL;
	}

	@ModifyExpressionValue(method = "changeForceLoad", at = @At(value = "CONSTANT", args = "intValue=30000000"))
	private static int beyondtheborder$widenMax(int limit) {
		return Limits.WALL;
	}
}
