package io.github.blaublue1303.createfixes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.simibubi.create.AllMenuTypes;
import com.simibubi.create.content.logistics.stockTicker.StockKeeperRequestMenu;
import com.simibubi.create.content.logistics.stockTicker.StockTickerBlockEntity;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;

/**
 * Fixes the Stock Keeper window running out of sync (Create PR #10471): the server opened the category menu, which
 * has one more slot, while the client showed the request menu.
 */
@Mixin(value = StockKeeperRequestMenu.class, remap = false)
public abstract class Issue10471StockKeeperMenuMixin {
	@Inject(method = "create", at = @At("HEAD"), cancellable = true)
	private static void createfixes$sameMenuAsClient(int id, Inventory inventory, StockTickerBlockEntity stockTicker,
		CallbackInfoReturnable<AbstractContainerMenu> cir) {
		cir.setReturnValue(new StockKeeperRequestMenu(AllMenuTypes.STOCK_KEEPER_REQUEST.get(), id, inventory, stockTicker));
	}
}
