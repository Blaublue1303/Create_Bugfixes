package io.github.blaublue1303.createfixes.mixin;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import com.simibubi.create.foundation.recipe.DummyCraftingContainer;

import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;

/**
 * Fixes Create issue #7724 (a Mechanical Mixer or Press does not give buckets, bottles and bowls back). Create puts
 * the used items into a dummy crafting grid of size 0 x 0. Minecraft 1.21 cuts the grid to its size, so no
 * item was left to give something back. Here the grid is one row that is as long as needed.
 */
@Mixin(value = DummyCraftingContainer.class, remap = false)
public abstract class Issue7724BasinRemainderMixin {
	@Shadow @Final private NonNullList<ItemStack> inv;

	/** Replaces the default method of {@link net.minecraft.world.inventory.CraftingContainer}. */
	public CraftingInput asCraftInput() {
		return CraftingInput.of(inv.size(), inv.isEmpty() ? 0 : 1, inv);
	}
}
