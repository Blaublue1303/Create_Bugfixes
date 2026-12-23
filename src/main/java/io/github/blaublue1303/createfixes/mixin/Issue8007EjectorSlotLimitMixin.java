package io.github.blaublue1303.createfixes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.simibubi.create.content.logistics.depot.DepotItemHandler;

/**
 * Fixes Create issues #8007 and #7681, second part: an ejector set to "any amount" stores 0 as its stack size and
 * reported that as slot limit, so other blocks thought nothing fits.
 */
@Mixin(value = DepotItemHandler.class, remap = false)
public abstract class Issue8007EjectorSlotLimitMixin {
	@Inject(method = "getSlotLimit", at = @At("RETURN"), cancellable = true)
	private void createfixes$anyAmountIsFullStack(int slot, CallbackInfoReturnable<Integer> cir) {
		if (cir.getReturnValueI() == 0)
			cir.setReturnValue(64);
	}
}
