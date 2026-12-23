package io.github.blaublue1303.createfixes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * Fixes Create issue #10218 (crash when an entity is exactly in line with a contraption block on all three axes). With
 * a distance of 0 no axis was chosen and the collision code read a missing one. A tiny distance gives it a
 * direction, like Create's own fix.
 */
@Mixin(targets = "com.simibubi.create.foundation.collision.ContinuousOBBCollider$ContinuousSeparationManifold", remap = false)
public abstract class Issue10218ContraptionCollisionMixin {
	@ModifyVariable(method = "separate", at = @At("HEAD"), argsOnly = true, ordinal = 0)
	private double createfixes$neverExactlyZero(double distance) {
		return distance == 0 ? 1.0E-9 : distance;
	}
}
