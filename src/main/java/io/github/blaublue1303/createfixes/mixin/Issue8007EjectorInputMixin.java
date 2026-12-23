package io.github.blaublue1303.createfixes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.simibubi.create.content.logistics.depot.DepotBehaviour;

import net.minecraft.world.item.ItemStack;

/**
 * Fixes Create issues #8007 and #7681 (an empty Weighted Ejector takes one item at a time, or nothing from a Brass
 * Funnel). The free space was limited by the stack size of the item on it, and "no item" has a stack size
 * of 1 since Minecraft 1.20.5.
 */
@Mixin(value = DepotBehaviour.class, remap = false)
public abstract class Issue8007EjectorInputMixin {
	@WrapOperation(method = "getRemainingSpace", at = @At(value = "INVOKE",
		target = "Lnet/minecraft/world/item/ItemStack;getMaxStackSize()I"))
	private int createfixes$emptyHasFullSpace(ItemStack held, Operation<Integer> original) {
		return held.isEmpty() ? 64 : original.call(held);
	}
}
