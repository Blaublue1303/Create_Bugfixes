package io.github.blaublue1303.createfixes.mixin;

import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.simibubi.create.content.equipment.toolbox.ToolboxInventory;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;

/**
 * Fixes Create issue #8761 (Toolboxes stuck in vaults and logistics systems). Two equal Toolboxes were never "the same
 * item", because their filter lists were compared by object identity. Now filters and contents are
 * compared by value, and the hash code fits to that.
 */
@Mixin(value = ToolboxInventory.class, remap = false)
public abstract class Issue8761ToolboxEqualsMixin {
	@WrapOperation(method = "equals", at = @At(value = "INVOKE", target = "Ljava/util/List;equals(Ljava/lang/Object;)Z"))
	private boolean createfixes$compareByValue(List<ItemStack> filters, Object otherFilters, Operation<Boolean> original,
		@Local(argsOnly = true) Object other) {
		return otherFilters instanceof List<?> && createfixes$sameItems(filters, (List<ItemStack>) otherFilters)
			&& createfixes$sameContents((IItemHandler) this, (IItemHandler) other);
	}

	@WrapOperation(method = "hashCode", at = @At(value = "INVOKE", target = "Ljava/util/List;hashCode()I"))
	private int createfixes$hashByValue(List<ItemStack> filters, Operation<Integer> original) {
		return ItemStack.hashStackList(filters);
	}

	@Unique
	private static boolean createfixes$sameItems(List<ItemStack> a, List<ItemStack> b) {
		return ItemStack.listMatches(a, b);
	}

	@Unique
	private static boolean createfixes$sameContents(IItemHandler a, IItemHandler b) {
		if (a.getSlots() != b.getSlots())
			return false;
		for (int slot = 0; slot < a.getSlots(); slot++)
			if (!ItemStack.matches(a.getStackInSlot(slot), b.getStackInSlot(slot)))
				return false;
		return true;
	}
}
