package com.zacmods.beyondtheborder.mixin;

import com.zacmods.beyondtheborder.Limits;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.world.level.border.WorldBorder;

/**
 * The first wall. Once the server has raised the cap, a border at vanilla's full size is stretched
 * to the new edge. Borders someone made smaller with /worldborder still work as usual.
 */
@Mixin(WorldBorder.class)
public abstract class WorldBorderMixin {
	@Shadow
	private int absoluteMaxSize;

	@Shadow
	public abstract double getSize();

	@Shadow
	public abstract double getLerpTarget();

	@Shadow
	public abstract void setSize(double size);

	@Inject(method = "setAbsoluteMaxSize(I)V", at = @At("TAIL"))
	private void beyondtheborder$openExistingBorder(int maxSize, CallbackInfo ci) {
		double size = this.getSize();

		// A border that is currently shrinking has a smaller target and must be left alone.
		if (this.absoluteMaxSize > Limits.VANILLA_EDGE
				&& this.getLerpTarget() >= Limits.VANILLA_FULL_SIZE
				&& size >= Limits.VANILLA_FULL_SIZE
				&& size != Limits.FULL_SIZE) {
			this.setSize(size);
		}
	}

	@ModifyVariable(method = "setSize(D)V", at = @At("HEAD"), argsOnly = true)
	private double beyondtheborder$openOnSet(double size) {
		return this.absoluteMaxSize > Limits.VANILLA_EDGE ? Limits.openSize(size) : size;
	}

	@ModifyVariable(method = "lerpSizeBetween(DDJJ)V", at = @At("HEAD"), argsOnly = true, ordinal = 1)
	private double beyondtheborder$openOnGrow(double to) {
		return this.absoluteMaxSize > Limits.VANILLA_EDGE ? Limits.openSize(to) : to;
	}
}
