package io.github.blaublue1303.createfixes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.simibubi.create.AllDataComponents;
import com.simibubi.create.content.logistics.filter.FilterItemStack;

import net.minecraft.world.item.ItemStack;

/**
 * Fixes empty list filters (Create PR #10843): Create ignores the settings of a filter without items, so an empty
 * deny list blocked everything. It denies nothing, so it has to let everything through.
 */
@Mixin(value = FilterItemStack.ListFilterItemStack.class, remap = false)
public abstract class Issue10843EmptyListFilterMixin {
	@Shadow public boolean shouldRespectNBT;
	@Shadow public boolean isBlacklist;

	@Inject(method = "<init>", at = @At("RETURN"))
	private void createfixes$readSettingsOfEmptyFilter(ItemStack filter, CallbackInfo ci) {
		shouldRespectNBT = filter.getOrDefault(AllDataComponents.FILTER_ITEMS_RESPECT_NBT, false);
		isBlacklist = filter.getOrDefault(AllDataComponents.FILTER_ITEMS_BLACKLIST, false);
	}
}
