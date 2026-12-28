package io.github.blaublue1303.createfixes.mixin.client;

import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.simibubi.create.content.logistics.BigItemStack;
import com.simibubi.create.content.logistics.stockTicker.StockKeeperRequestScreen;

/**
 * Fixes Create issue #10862 (the game freezes or crashes when ordering recipes from an endless stock). Create hands out
 * the ingredients one by one. An endless stock counts as one billion items, so this took forever. Now at most
 * one million of each ingredient are looked at, far more than one order can hold.
 */
@Mixin(value = StockKeeperRequestScreen.class, remap = false)
public abstract class Issue10862InfiniteIngredientsMixin {
	@Unique
	private static final int createfixes$MAX_COUNT = 1_000_000;

	@Inject(method = "resolveIngredientAmounts", at = @At("HEAD"))
	private void createfixes$limitEndlessStock(List<List<BigItemStack>> validIngredients,
		CallbackInfoReturnable<List<List<BigItemStack>>> cir) {
		// These entries were made for this calculation only, so changing them affects nothing else.
		for (List<BigItemStack> entries : validIngredients)
			for (BigItemStack entry : entries)
				entry.count = Math.min(entry.count, createfixes$MAX_COUNT);
	}
}
