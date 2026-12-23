package io.github.blaublue1303.createfixes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.simibubi.create.foundation.fluid.FluidHelper;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * Fixes filling a stack of items at a tank (Create PR #10351). Items of some mods report the amount for the whole
 * stack, but only one item is filled at a time.
 */
@Mixin(value = FluidHelper.class, remap = false)
public abstract class Issue10351FillStackMixin {
	@WrapOperation(method = "tryFillItemFromBE", at = @At(value = "INVOKE",
		target = "Lcom/simibubi/create/content/fluids/transfer/GenericItemFilling;getRequiredAmountForItem(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/item/ItemStack;Lnet/neoforged/neoforge/fluids/FluidStack;)I"))
	private static int createfixes$amountForOneItem(Level level, ItemStack stack, FluidStack fluid, Operation<Integer> original) {
		return original.call(level, stack.copyWithCount(1), fluid);
	}
}
