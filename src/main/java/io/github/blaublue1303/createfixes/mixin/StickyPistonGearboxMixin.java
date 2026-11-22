package io.github.blaublue1303.createfixes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.simibubi.create.content.contraptions.piston.PistonContraption;
import com.simibubi.create.content.kinetics.gearbox.GearboxBlock;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.PushReaction;

/**
 * Fixes Create issue #8081 (Gearboxes cannot be retracted by sticky Mechanical Pistons).
 *
 * <p>{@link GearboxBlock} reports {@link PushReaction#PUSH_ONLY} for vanilla pistons, and the
 * Mechanical Piston also stops pulling at any PUSH_ONLY block while retracting. Every other mover
 * (bearings, gantries, pulleys) moves gearboxes fine, so here the Mechanical Piston treats a
 * gearbox as a normal block. Vanilla pistons keep the original behaviour.
 */
@Mixin(value = PistonContraption.class, remap = false)
public abstract class StickyPistonGearboxMixin {

	@WrapOperation(
		method = "addToInitialFrontier",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/world/level/block/state/BlockState;getPistonPushReaction()Lnet/minecraft/world/level/material/PushReaction;"
		)
	)
	private PushReaction createfixes$pullGearboxes(BlockState state, Operation<PushReaction> original) {
		PushReaction reaction = original.call(state);
		if (reaction == PushReaction.PUSH_ONLY && state.getBlock() instanceof GearboxBlock)
			return PushReaction.NORMAL;
		return reaction;
	}
}
