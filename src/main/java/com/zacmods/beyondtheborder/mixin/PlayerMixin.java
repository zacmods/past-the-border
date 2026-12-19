package com.zacmods.beyondtheborder.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.zacmods.beyondtheborder.Limits;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import net.minecraft.world.entity.player.Player;

/**
 * The second wall. Every tick the game drags players back to 29,999,999, whatever the border says.
 * This runs on the client too, which is why players need the mod as well as the server. On a server
 * without the mod the border is never opened, so the normal wall stays.
 */
@Mixin(Player.class)
public abstract class PlayerMixin {
	@ModifyExpressionValue(method = "tick", at = @At(value = "CONSTANT", args = "doubleValue=2.9999999E7"))
	private double beyondtheborder$moveWallPositive(double limit) {
		return this.beyondtheborder$isOpen() ? Limits.PLAYER_WALL : limit;
	}

	@ModifyExpressionValue(method = "tick", at = @At(value = "CONSTANT", args = "doubleValue=-2.9999999E7"))
	private double beyondtheborder$moveWallNegative(double limit) {
		return this.beyondtheborder$isOpen() ? -Limits.PLAYER_WALL : limit;
	}

	@Unique
	private boolean beyondtheborder$isOpen() {
		return Limits.isOpen(((Player) (Object) this).level().getWorldBorder());
	}
}
