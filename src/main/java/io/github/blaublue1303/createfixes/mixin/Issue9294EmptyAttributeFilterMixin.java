package io.github.blaublue1303.createfixes.mixin;

import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.simibubi.create.content.logistics.filter.AttributeFilterWhitelistMode;
import com.simibubi.create.content.logistics.filter.FilterItemStack;
import com.simibubi.create.content.logistics.item.filter.attribute.ItemAttribute;

import net.createmod.catnip.data.Pair;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Fixes empty attribute filters (Create PR #9294): "deny" and "match all" without any attribute exclude nothing,
 * but Create only let the filter item itself through. An empty "match any" filter still matches nothing.
 */
@Mixin(value = FilterItemStack.AttributeFilterItemStack.class, remap = false)
public abstract class Issue9294EmptyAttributeFilterMixin {
	@Shadow public AttributeFilterWhitelistMode whitelistMode;
	@Shadow public List<Pair<ItemAttribute, Boolean>> attributeTests;

	@Inject(method = "test(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/item/ItemStack;Z)Z", at = @At("HEAD"), cancellable = true)
	private void createfixes$emptyFilterExcludesNothing(Level world, ItemStack stack, boolean matchNBT, CallbackInfoReturnable<Boolean> cir) {
		if (attributeTests.isEmpty() && whitelistMode != AttributeFilterWhitelistMode.WHITELIST_DISJ)
			cir.setReturnValue(true);
	}
}
