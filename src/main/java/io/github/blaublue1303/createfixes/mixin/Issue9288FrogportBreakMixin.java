package io.github.blaublue1303.createfixes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.simibubi.create.content.logistics.packagePort.PackagePortBlockEntity;
import com.simibubi.create.content.logistics.packagePort.PackagePortTarget;
import com.simibubi.create.content.logistics.packagePort.frogport.FrogportBlockEntity;

import net.minecraft.world.item.ItemStack;

/**
 * Fixes Create issue #9288 (breaking a Frogport while its tongue holds a package deletes the package). The package is
 * in none of the inventories at that moment, so it was not dropped.
 */
@Mixin(value = PackagePortBlockEntity.class, remap = false)
public abstract class Issue9288FrogportBreakMixin {
	@Shadow public PackagePortTarget target;

	@Shadow
	public abstract void drop(ItemStack box);

	@Inject(method = "destroy", at = @At("TAIL"))
	private void createfixes$dropPackageInMotion(CallbackInfo ci) {
		if (!((Object) this instanceof FrogportBlockEntity frogport) || frogport.getLevel().isClientSide())
			return;
		ItemStack box = frogport.animatedPackage;
		if (box == null || !frogport.isAnimationInProgress())
			return;
		// These targets already got the package when the animation started; it is only shown.
		if (frogport.currentlyDepositing && target != null && target.depositImmediately())
			return;
		frogport.animatedPackage = null;
		drop(box);
	}
}
