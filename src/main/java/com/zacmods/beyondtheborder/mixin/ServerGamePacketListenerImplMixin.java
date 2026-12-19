package com.zacmods.beyondtheborder.mixin;

import com.zacmods.beyondtheborder.Limits;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.server.network.ServerGamePacketListenerImpl;

/** The server's copy of the second wall, applied to every movement a player sends. */
@Mixin(ServerGamePacketListenerImpl.class)
public abstract class ServerGamePacketListenerImplMixin {
	@Inject(method = "clampHorizontal(D)D", at = @At("HEAD"), cancellable = true)
	private static void beyondtheborder$widenMovement(double value, CallbackInfoReturnable<Double> cir) {
		cir.setReturnValue(Math.clamp(value, (double) -Limits.WALL, (double) Limits.WALL));
	}
}
