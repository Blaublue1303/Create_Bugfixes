package io.github.blaublue1303.createfixes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.simibubi.create.content.logistics.depot.EjectorBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * Fixes Weighted Ejectors far away from the world centre (Create PR #10395), part 2: the start position was
 * calculated with float, which cannot hold half blocks at large coordinates.
 */
@Mixin(value = EjectorBlockEntity.class, remap = false)
public abstract class Issue10395EjectorLaunchMixin {
	@WrapOperation(method = "activateDeferred", at = @At(value = "INVOKE",
		target = "Lnet/minecraft/world/entity/Entity;setPos(DDD)V"))
	private void createfixes$exactStart(Entity entity, double x, double y, double z, Operation<Void> original) {
		BlockPos pos = ((BlockEntity) (Object) this).getBlockPos();
		original.call(entity, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5);
	}
}
