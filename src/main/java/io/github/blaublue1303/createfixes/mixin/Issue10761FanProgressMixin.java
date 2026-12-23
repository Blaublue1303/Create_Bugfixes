package io.github.blaublue1303.createfixes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.simibubi.create.content.kinetics.belt.behaviour.TransportedItemStackHandlerBehaviour.TransportedResult;
import com.simibubi.create.content.kinetics.belt.transport.TransportedItemStack;
import com.simibubi.create.content.kinetics.fan.processing.FanProcessing;
import com.simibubi.create.content.kinetics.fan.processing.FanProcessingType;

import net.minecraft.world.level.Level;

/**
 * Fixes Create issue #10761 (two fans with different effects block each other on belts and depots). A fan reset the
 * progress of an item even if it cannot process that item at all. For items lying in the world Create
 * already leaves the progress alone.
 */
@Mixin(value = FanProcessing.class, remap = false)
public abstract class Issue10761FanProgressMixin {
	@Inject(method = "applyProcessing(Lcom/simibubi/create/content/kinetics/belt/transport/TransportedItemStack;Lnet/minecraft/world/level/Level;Lcom/simibubi/create/content/kinetics/fan/processing/FanProcessingType;)Lcom/simibubi/create/content/kinetics/belt/behaviour/TransportedItemStackHandlerBehaviour$TransportedResult;",
		at = @At("HEAD"), cancellable = true)
	private static void createfixes$keepOtherProgress(TransportedItemStack transported, Level level, FanProcessingType type,
		CallbackInfoReturnable<TransportedResult> cir) {
		boolean otherFanAtWork = transported.processedBy != null && transported.processedBy != type
			&& transported.processingTime >= 0;
		if (otherFanAtWork && !type.canProcess(transported.stack, level))
			cir.setReturnValue(TransportedResult.doNothing());
	}
}
