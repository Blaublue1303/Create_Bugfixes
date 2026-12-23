package io.github.blaublue1303.createfixes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.simibubi.create.content.logistics.packager.InventorySummary;
import com.simibubi.create.content.logistics.packager.PackagerBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.inventory.InvManipulationBehaviour;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * Fixes Factory Gauges that order too much (Create issues #9987 and #10486). A Packager remembers what is in its
 * inventory and reports new items as "arrived". Three things went wrong:
 * <ul>
 *   <li>The remembered list pointed at the real stacks of the chest. When a stack was taken out, the entry turned
 *   into "nothing" and the stock was read as 0 or items were reported twice. Now copies are kept.</li>
 *   <li>For a moment after a block update the Packager has no connection to its inventory and reported an empty
 *   stock. Now the last known stock counts for up to two seconds. If the inventory is really gone, the
 *   stock is empty as before.</li>
 *   <li>In singleplayer the client part of the Packager reported every arrival a second time.</li>
 * </ul>
 */
@Mixin(value = PackagerBlockEntity.class, remap = false)
public abstract class Issue10486PackagerStockMixin {
	/** How long the last known stock counts while the inventory cannot be reached. */
	@Unique
	private static final int createfixes$GRACE_TICKS = 40;

	@Shadow public InvManipulationBehaviour targetInventory;
	@Shadow private InventorySummary availableItems;

	@Unique
	private long createfixes$unreachableSince = -1;

	@Inject(method = "getAvailableItems*", at = @At("HEAD"), cancellable = true)
	private void createfixes$bridgeShortGaps(CallbackInfoReturnable<InventorySummary> cir) {
		Level level = ((BlockEntity) (Object) this).getLevel();
		if (level == null)
			return;
		if (targetInventory.getInventory() != null) {
			createfixes$unreachableSince = -1;
			return;
		}
		long now = level.getGameTime();
		if (createfixes$unreachableSince < 0)
			createfixes$unreachableSince = now;
		if (availableItems != null && now - createfixes$unreachableSince <= createfixes$GRACE_TICKS) {
			cir.setReturnValue(availableItems);
			return;
		}
		// Really gone. Forget the old stock, so that a later inventory is not reported as an arrival.
		availableItems = null;
		cir.setReturnValue(new InventorySummary());
	}

	@WrapOperation(method = "getAvailableItems*", at = @At(value = "INVOKE",
		target = "Lcom/simibubi/create/content/logistics/packager/InventorySummary;add(Lnet/minecraft/world/item/ItemStack;)V"))
	private void createfixes$rememberCopies(InventorySummary summary, ItemStack stack, Operation<Void> original) {
		original.call(summary, stack.copy());
	}

	@Inject(method = "submitNewArrivals", at = @At("HEAD"), cancellable = true)
	private void createfixes$onlyOnServer(InventorySummary before, InventorySummary after, CallbackInfo ci) {
		Level level = ((BlockEntity) (Object) this).getLevel();
		if (level != null && level.isClientSide())
			ci.cancel();
	}
}
