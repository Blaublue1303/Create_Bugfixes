package io.github.blaublue1303.createfixes.mixin;

import java.util.IdentityHashMap;
import java.util.Map;

import org.apache.commons.lang3.mutable.MutableBoolean;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.google.common.collect.Multimap;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import com.simibubi.create.content.logistics.packager.IdentifiedInventory;
import com.simibubi.create.content.logistics.packager.InventorySummary;
import com.simibubi.create.content.logistics.packager.PackagerBlockEntity;
import com.simibubi.create.content.logistics.packager.PackagingRequest;
import com.simibubi.create.content.logistics.packagerLink.LogisticallyLinkedBehaviour;
import com.simibubi.create.content.logistics.packagerLink.LogisticsManager;
import com.simibubi.create.content.logistics.stockTicker.PackageOrderWithCrafts;

import net.createmod.catnip.data.Pair;
import net.minecraft.world.item.ItemStack;

/**
 * Fixes Create issue #10054 (orders with the same item in several slots arrive incomplete). Every slot was checked
 * against the full stock of a Packager, although the slots before it had already claimed some of it. The Packager then
 * could not deliver everything, and other Packagers that still had the item were not asked. Now items that are
 * already claimed no longer count as available.
 */
@Mixin(value = LogisticsManager.class, remap = false)
public abstract class Issue10054RepeatedItemsMixin {
	@WrapOperation(method = "findPackagersForRequest", at = @At(value = "INVOKE",
		target = "Lcom/simibubi/create/content/logistics/packagerLink/LogisticallyLinkedBehaviour;processRequest(Lnet/minecraft/world/item/ItemStack;ILjava/lang/String;ILorg/apache/commons/lang3/mutable/MutableBoolean;ILcom/simibubi/create/content/logistics/stockTicker/PackageOrderWithCrafts;Lcom/simibubi/create/content/logistics/packager/IdentifiedInventory;)Lnet/createmod/catnip/data/Pair;"))
	private static Pair<PackagerBlockEntity, PackagingRequest> createfixes$countClaimedItems(LogisticallyLinkedBehaviour link,
		ItemStack stack, int amount, String address, int linkIndex, MutableBoolean finalLink, int orderId,
		PackageOrderWithCrafts context, IdentifiedInventory ignored,
		Operation<Pair<PackagerBlockEntity, PackagingRequest>> original,
		@Share("claimed") LocalRef<Map<PackagerBlockEntity, InventorySummary>> claimedRef, @Share("short") LocalRef<Boolean> shortRef) {
		Pair<PackagerBlockEntity, PackagingRequest> request =
			original.call(link, stack, amount, address, linkIndex, finalLink, orderId, context, ignored);
		if (request == null)
			return null;
		Map<PackagerBlockEntity, InventorySummary> claimed = claimedRef.get();
		if (claimed == null)
			claimedRef.set(claimed = new IdentityHashMap<>());
		PackagerBlockEntity packager = request.getFirst();
		InventorySummary ofPackager = claimed.computeIfAbsent(packager, p -> new InventorySummary());
		int free = packager.getAvailableItems().getCountOf(stack) - ofPackager.getCountOf(stack);
		if (request.getSecond().getCount() > free) {
			shortRef.set(true);
			if (free <= 0)
				return null;
			request = original.call(link, stack, free, address, linkIndex, finalLink, orderId, context, ignored);
			if (request == null)
				return null;
		}
		ofPackager.add(stack.copyWithCount(1), request.getSecond().getCount());
		return request;
	}

	/** If the stock is too small for the whole order, the last package still has to be marked as the last one. */
	@Inject(method = "findPackagersForRequest", at = @At("RETURN"))
	private static void createfixes$markLastPackage(CallbackInfoReturnable<Multimap<PackagerBlockEntity, PackagingRequest>> cir,
		@Local MutableBoolean finalLinkTracker, @Share("short") LocalRef<Boolean> shortRef) {
		if (shortRef.get() != null)
			finalLinkTracker.setTrue();
	}
}
