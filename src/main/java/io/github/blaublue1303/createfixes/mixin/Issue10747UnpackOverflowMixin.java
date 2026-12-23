package io.github.blaublue1303.createfixes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.simibubi.create.impl.unpacking.DefaultUnpackingHandler;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.items.IItemHandler;

/**
 * Fixes Create issue #10747 (a Packager deletes items when it unpacks into an inventory that is nearly full). Create
 * first asks the inventory whether everything fits. Some mods answer yes although it does not, and the rest was
 * thrown away. Now the rest is dropped next to the Packager.
 */
@Mixin(value = DefaultUnpackingHandler.class, remap = false)
public abstract class Issue10747UnpackOverflowMixin {
	@WrapOperation(method = "unpack", at = @At(value = "INVOKE",
		target = "Lnet/neoforged/neoforge/items/ItemHandlerHelper;insertItemStacked(Lnet/neoforged/neoforge/items/IItemHandler;Lnet/minecraft/world/item/ItemStack;Z)Lnet/minecraft/world/item/ItemStack;"))
	private ItemStack createfixes$dropWhatDoesNotFit(IItemHandler inventory, ItemStack stack, boolean simulate,
		Operation<ItemStack> original, @Local(argsOnly = true) Level level, @Local(argsOnly = true) BlockPos pos,
		@Local(argsOnly = true) Direction side) {
		ItemStack rest = original.call(inventory, stack, simulate);
		if (!simulate && !rest.isEmpty())
			Block.popResource(level, side == null ? pos.above() : pos.relative(side), rest);
		return rest;
	}
}
