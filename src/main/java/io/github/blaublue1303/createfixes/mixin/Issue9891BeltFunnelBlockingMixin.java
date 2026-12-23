package io.github.blaublue1303.createfixes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Cancellable;
import com.llamalad7.mixinextras.sugar.Local;
import com.simibubi.create.content.kinetics.belt.transport.BeltFunnelInteractionHandler;

import net.minecraft.core.Direction;

/**
 * Fixes items slipping past a belt funnel at a full vault (Create PR #9891).
 *
 * <p>While the belt waits for a change in the vault, Create skips the funnel, even if the funnel stands across
 * the belt and should stop the items. The item then falls off the end. Funnels beside the belt still let
 * items pass.
 */
@Mixin(value = BeltFunnelInteractionHandler.class, remap = false)
public abstract class Issue9891BeltFunnelBlockingMixin {
	@ModifyExpressionValue(method = "checkForFunnels", at = @At(value = "INVOKE",
		target = "Lcom/simibubi/create/foundation/blockEntity/behaviour/inventory/VersionedInventoryTrackerBehaviour;stillWaiting(Lcom/simibubi/create/foundation/blockEntity/behaviour/inventory/InvManipulationBehaviour;)Z"))
	private static boolean createfixes$keepBlocking(boolean waiting, @Local(ordinal = 0) Direction funnelFacing,
		@Local(ordinal = 1) Direction movementFacing, @Cancellable CallbackInfoReturnable<Boolean> cir) {
		if (waiting && funnelFacing == movementFacing.getOpposite())
			cir.setReturnValue(true);
		return waiting;
	}
}
