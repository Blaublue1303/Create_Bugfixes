package io.github.blaublue1303.createfixes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.simibubi.create.content.logistics.depot.EjectorBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;

/**
 * Fixes Weighted Ejectors far away from the world centre (Create PR #10395), part 1: an entity that lands on the
 * ejector may stand a rounding error above or below the block border. Minecraft's own "block I stand on"
 * position copes with that, the plain block position does not.
 */
@Mixin(value = EjectorBlock.class, remap = false)
public abstract class Issue10395EjectorBlockMixin {
	@SuppressWarnings("deprecation")
	@WrapOperation(method = "updateEntityAfterFallOn", at = @At(value = "INVOKE",
		target = "Lnet/minecraft/world/entity/Entity;blockPosition()Lnet/minecraft/core/BlockPos;"))
	private BlockPos createfixes$blockUnderEntity(Entity entity, Operation<BlockPos> original) {
		return entity.getOnPosLegacy();
	}
}
