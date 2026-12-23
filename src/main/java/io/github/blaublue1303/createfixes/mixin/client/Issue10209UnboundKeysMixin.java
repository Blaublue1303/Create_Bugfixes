package io.github.blaublue1303.createfixes.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.mojang.blaze3d.platform.InputConstants;
import com.simibubi.create.AllKeys;

/**
 * Fixes Create issue #10209 (errors when one of Create's keys is not bound). An unbound key has the code -1, which must
 * not be passed on to the window system.
 */
@Mixin(value = AllKeys.class, remap = false)
public abstract class Issue10209UnboundKeysMixin {
	@Inject(method = "isKeyDown", at = @At("HEAD"), cancellable = true)
	private static void createfixes$unboundIsNeverDown(int key, CallbackInfoReturnable<Boolean> cir) {
		if (key == InputConstants.UNKNOWN.getValue())
			cir.setReturnValue(false);
	}
}
