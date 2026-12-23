package io.github.blaublue1303.createfixes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.simibubi.create.content.logistics.packager.PackagerItemHandler;

import net.minecraft.world.item.ItemStack;

/**
 * Fixes a package lost in the Packager (Create PR #10426): other mods may ask an inventory for 0 items.
 * The Packager then handed out its box as if it had been taken and emptied itself.
 */
@Mixin(value = PackagerItemHandler.class, remap = false)
public abstract class Issue10426PackagerSimulateMixin {
	@Inject(method = "extractItem", at = @At("HEAD"), cancellable = true)
	private void createfixes$nothingRequested(int slot, int amount, boolean simulate, CallbackInfoReturnable<ItemStack> cir) {
		if (amount <= 0)
			cir.setReturnValue(ItemStack.EMPTY);
	}
}
