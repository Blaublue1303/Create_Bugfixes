package io.github.blaublue1303.createfixes.mixin;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.simibubi.create.AllRecipeTypes;
import com.simibubi.create.content.kinetics.millstone.MillingRecipe;
import com.simibubi.create.content.kinetics.millstone.MillstoneBlockEntity;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.wrapper.RecipeWrapper;

/**
 * Fixes Millstones that destroy items (reported in Create PR #10541). The Millstone should stop when its output is
 * full, but it compares with a slot limit of 99, which stacks of 64 never reach. It went on grinding and
 * the results disappeared. Now it waits until every possible result of the next craft has room.
 */
@Mixin(value = MillstoneBlockEntity.class, remap = false)
public abstract class Issue10541MillstoneFullOutputMixin {
	@Shadow public ItemStackHandler inputInv;
	@Shadow public ItemStackHandler outputInv;
	@Shadow private MillingRecipe lastRecipe;

	@Shadow public int timer;

	@Inject(method = "tick", cancellable = true, at = @At(value = "INVOKE", ordinal = 0,
		target = "Lnet/neoforged/neoforge/items/ItemStackHandler;getSlots()I"))
	private void createfixes$waitForRoom(CallbackInfo ci) {
		// Without a running timer this tick only looks for a recipe, nothing is ground.
		if (timer > 0 && !inputInv.getStackInSlot(0).isEmpty() && !createfixes$resultsFit())
			ci.cancel();
	}

	@Unique
	private boolean createfixes$resultsFit() {
		int free = 0;
		for (int slot = 0; slot < outputInv.getSlots(); slot++)
			if (outputInv.getStackInSlot(slot).isEmpty())
				free++;
		if (free == outputInv.getSlots())
			return true;

		RecipeWrapper input = new RecipeWrapper(inputInv);
		Level level = ((BlockEntity) (Object) this).getLevel();
		if (lastRecipe == null || !lastRecipe.matches(input, level)) {
			// Same lookup as Create does when the time is up, for example after the world was loaded.
			Optional<RecipeHolder<MillingRecipe>> recipe = AllRecipeTypes.MILLING.find(input, level);
			if (recipe.isEmpty())
				return true;
			lastRecipe = recipe.get().value();
		}

		List<ItemStack> results = new ArrayList<>();
		for (ProcessingOutput output : lastRecipe.getRollableResults())
			results.add(output.getStack());
		results.add(inputInv.getStackInSlot(0).getCraftingRemainingItem());
		if (free >= results.size())
			return true;

		ItemStackHandler trial = new ItemStackHandler(outputInv.getSlots());
		for (int slot = 0; slot < outputInv.getSlots(); slot++)
			trial.setStackInSlot(slot, outputInv.getStackInSlot(slot).copy());
		for (ItemStack result : results)
			if (!ItemHandlerHelper.insertItemStacked(trial, result.copy(), false).isEmpty())
				return false;
		return true;
	}
}
