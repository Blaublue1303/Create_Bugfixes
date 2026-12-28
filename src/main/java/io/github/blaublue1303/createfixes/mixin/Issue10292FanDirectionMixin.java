package io.github.blaublue1303.createfixes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.simibubi.create.content.kinetics.fan.AirCurrent;

import net.minecraft.core.Direction;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Fixes Create issues #10292 and #9416 (fans blow past Drills and Pistons in some directions only). Create looks for a gap
 * at points that lie exactly on the edge of such blocks. On an edge the game always counts the higher side, so the same
 * gap was found for one direction and missed for the opposite one. Now the points lie a tiny bit further out, and every
 * direction behaves like the ones that already let the air through.
 */
@Mixin(value = AirCurrent.class, remap = false)
public abstract class Issue10292FanDirectionMixin {
	@WrapOperation(method = "findMaxDepth", at = @At(value = "INVOKE",
		target = "Lnet/minecraft/world/phys/shapes/VoxelShape;min(Lnet/minecraft/core/Direction$Axis;DD)D"))
	private static double createfixes$sameGapForMin(VoxelShape shape, Direction.Axis axis, double a, double b, Operation<Double> original) {
		return original.call(shape, axis, createfixes$outwards(a), createfixes$outwards(b));
	}

	@WrapOperation(method = "findMaxDepth", at = @At(value = "INVOKE",
		target = "Lnet/minecraft/world/phys/shapes/VoxelShape;max(Lnet/minecraft/core/Direction$Axis;DD)D"))
	private static double createfixes$sameGapForMax(VoxelShape shape, Direction.Axis axis, double a, double b, Operation<Double> original) {
		return original.call(shape, axis, createfixes$outwards(a), createfixes$outwards(b));
	}

	@Unique
	private static double createfixes$outwards(double coordinate) {
		return coordinate + (coordinate - 0.5) * 0.004;
	}
}
