package io.github.blaublue1303.createfixes.mixin;

import java.util.ArrayList;
import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.simibubi.create.content.logistics.BigItemStack;
import com.simibubi.create.content.logistics.packager.InventorySummary;
import com.simibubi.create.content.logistics.packager.repackager.PackageRepackageHelper;
import com.simibubi.create.content.logistics.stockTicker.PackageOrderWithCrafts.CraftingEntry;

import net.minecraft.world.item.ItemStack;

/**
 * Fixes Create issues #8082 / #8600 / #10482 (the Re-Packager duplicates or deletes items when an order
 * with recipes is repacked, e.g. for a Factory Gauge whose ingredients come from several Stock Links).
 *
 * <p>{@code PackageRepackageHelper.repackBasedOnRecipes} builds one package per craft:
 * <ol>
 *   <li>It takes the ingredients of a craft one by one out of the collected items. If one is missing it
 *   stops, but the ingredients it already took are gone: they are neither in a recipe package nor in the
 *   leftover package. This mixin only starts a craft when all of its ingredients are there.</li>
 *   <li>A recipe of which not a single craft is possible is still added as a package stack with count 0.
 *   The Packager takes the box before it counts down, so one full recipe package leaves the Re-Packager
 *   out of nothing (the dupe). This mixin drops such empty entries.</li>
 * </ol>
 * Both hooks are small wrappers, so other mods that change the same method (e.g. Big Create Auto Crafter)
 * keep working.
 */
@Mixin(value = PackageRepackageHelper.class, remap = false)
public abstract class Issue8082RepackagerDupeMixin {

	@WrapOperation(method = "repackBasedOnRecipes", at = @At(value = "INVOKE",
		target = "Lcom/simibubi/create/content/logistics/packager/InventorySummary;getCountOf(Lnet/minecraft/world/item/ItemStack;)I"))
	private int createfixes$onlyWholeCrafts(InventorySummary summary, ItemStack stack, Operation<Integer> original,
		@Local CraftingEntry craftingEntry, @Local BigItemStack required) {
		int count = original.call(summary, stack);
		if (count > 0 && required == createfixes$firstIngredient(craftingEntry) && !createfixes$canCraftOnce(summary, craftingEntry))
			return 0; // stop before anything is taken out
		return count;
	}

	@WrapOperation(method = "repackBasedOnRecipes", at = @At(value = "INVOKE", target = "Ljava/util/List;add(Ljava/lang/Object;)Z"))
	private boolean createfixes$skipEmptyRecipePackages(List<Object> packages, Object element, Operation<Boolean> original) {
		if (element instanceof BigItemStack box && box.count <= 0)
			return false;
		return original.call(packages, element);
	}

	@Unique
	private static BigItemStack createfixes$firstIngredient(CraftingEntry entry) {
		for (BigItemStack stack : entry.pattern().stacks())
			if (!stack.stack.isEmpty())
				return stack;
		return null;
	}

	/** Whether the summary holds every ingredient of one craft (the same item may be needed several times). */
	@Unique
	private static boolean createfixes$canCraftOnce(InventorySummary summary, CraftingEntry entry) {
		List<ItemStack> kinds = new ArrayList<>();
		List<Integer> needed = new ArrayList<>();
		Ingredients:
		for (BigItemStack required : entry.pattern().stacks()) {
			if (required.stack.isEmpty())
				continue;
			for (int i = 0; i < kinds.size(); i++) {
				if (ItemStack.isSameItemSameComponents(kinds.get(i), required.stack)) {
					needed.set(i, needed.get(i) + 1);
					continue Ingredients;
				}
			}
			kinds.add(required.stack);
			needed.add(1);
		}
		for (int i = 0; i < kinds.size(); i++)
			if (summary.getCountOf(kinds.get(i)) < needed.get(i))
				return false;
		return true;
	}
}
