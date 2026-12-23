package io.github.blaublue1303.createfixes.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.simibubi.create.content.equipment.toolbox.ToolboxHandlerClient;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.HitResult;

/**
 * Fixes Create issue #10809 (crash on middle click near a Toolbox). Some entities have no item to pick and answer with
 * null instead of an empty stack.
 */
@Mixin(value = ToolboxHandlerClient.class, remap = false)
public abstract class Issue10809ToolboxPickMixin {
	@WrapOperation(method = "onPickItem", at = @At(value = "INVOKE",
		target = "Lnet/minecraft/world/entity/Entity;getPickedResult(Lnet/minecraft/world/phys/HitResult;)Lnet/minecraft/world/item/ItemStack;"))
	private static ItemStack createfixes$neverNull(Entity entity, HitResult hit, Operation<ItemStack> original) {
		ItemStack picked = original.call(entity, hit);
		return picked == null ? ItemStack.EMPTY : picked;
	}
}
