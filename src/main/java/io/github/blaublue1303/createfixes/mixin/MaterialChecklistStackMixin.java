package io.github.blaublue1303.createfixes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.simibubi.create.content.schematics.cannon.MaterialChecklist;

import net.minecraft.world.item.ItemStack;

/**
 * Fixes the stack count in the Material Checklist for items that do not stack to 64 (changed in Create's next version):
 * 32 ender pearls are 2 stacks, not half a stack.
 */
@Mixin(value = MaterialChecklist.class, remap = false)
public abstract class MaterialChecklistStackMixin {
	@ModifyExpressionValue(method = "entry", at = @At(value = "CONSTANT", args = "intValue=64"))
	private int createfixes$realStackSize(int stackSize, @Local(argsOnly = true) ItemStack item) {
		return Math.max(1, item.getMaxStackSize());
	}
}
