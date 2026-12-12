package io.github.blaublue1303.createfixes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.simibubi.create.content.logistics.box.PackageItem;
import com.simibubi.create.content.logistics.packagePort.frogport.FrogportBlockEntity;
import com.simibubi.create.content.logistics.packager.PackagerItemHandler;
import com.simibubi.create.foundation.item.ItemHelper;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;

/**
 * Fixes Create issue #7743 (a Frogport on top of a Packager sends out packages addressed to itself).
 *
 * <p>{@code FrogportBlockEntity#tryPullingFrom} skips packages that match the Frogport's own address,
 * except when the inventory below is a Packager. Those packages then ride the chain once around and
 * land in the same Frogport again. The Ponder scene says a Frogport never sends out packages with its
 * own address, so here the Packager is treated like every other inventory: matching packages stay in
 * the Packager, where funnels, chutes or players can take them out.
 */
@Mixin(value = FrogportBlockEntity.class, remap = false)
public abstract class Issue7743FrogportOwnAddressMixin {

	@Inject(method = "tryPullingFrom", at = @At("HEAD"), cancellable = true)
	private void createfixes$keepOwnPackagesInPackager(IItemHandler handler, CallbackInfoReturnable<Boolean> cir) {
		if (!(handler instanceof PackagerItemHandler))
			return;

		FrogportBlockEntity self = (FrogportBlockEntity) (Object) this;
		String filterString = self.getFilterString();
		if (filterString == null)
			return; // no address set: Create's behaviour is already correct

		ItemStack extract = ItemHelper.extract(handler,
			stack -> PackageItem.isPackage(stack) && !PackageItem.matchAddress(stack, filterString), false);
		if (!extract.isEmpty())
			self.startAnimation(extract, true);
		cir.setReturnValue(!extract.isEmpty());
	}
}
