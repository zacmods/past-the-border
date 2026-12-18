package com.zacmods.pasttheborder.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.zacmods.pasttheborder.Limits;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import net.minecraft.world.entity.Entity;

/** Lets teleports, vehicles and saved entities keep positions past 30,000,000. */
@Mixin(Entity.class)
public abstract class EntityMixin {
	@WrapOperation(
			method = "absSnapTo(DDD)V",
			at = @At(value = "INVOKE", target = "Ljava/lang/Math;clamp(DDD)D")
	)
	private double pasttheborder$widenSnap(double value, double min, double max, Operation<Double> original) {
		return original.call(value, (double) -Limits.WALL, (double) Limits.WALL);
	}

	@ModifyExpressionValue(method = "load", at = @At(value = "CONSTANT", args = "doubleValue=3.0000512E7"))
	private double pasttheborder$widenLoadPositive(double limit) {
		return Limits.ENTITY_WALL;
	}

	@ModifyExpressionValue(method = "load", at = @At(value = "CONSTANT", args = "doubleValue=-3.0000512E7"))
	private double pasttheborder$widenLoadNegative(double limit) {
		return -Limits.ENTITY_WALL;
	}
}
