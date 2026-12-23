package io.github.blaublue1303.createfixes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.simibubi.create.content.redstone.smartObserver.SmartObserverBlock;
import com.simibubi.create.content.redstone.smartObserver.SmartObserverBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringBehaviour;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;

/**
 * Fixes Smart Observers seeing every placed Shulker Box as empty (Create PR #10026). The filter is tested against a
 * fresh item of the block; here the content of the box is added first.
 */
@Mixin(value = SmartObserverBlockEntity.class, remap = false)
public abstract class Issue10026SmartObserverShulkerMixin {
	@WrapOperation(method = "tick", at = @At(value = "INVOKE", ordinal = 0,
		target = "Lcom/simibubi/create/foundation/blockEntity/behaviour/filtering/FilteringBehaviour;test(Lnet/minecraft/world/item/ItemStack;)Z"))
	private boolean createfixes$testWithContent(FilteringBehaviour filtering, ItemStack stack, Operation<Boolean> original) {
		BlockEntity self = (BlockEntity) (Object) this;
		BlockPos target = self.getBlockPos().relative(SmartObserverBlock.getTargetDirection(self.getBlockState()));
		if (self.getLevel().getBlockEntity(target) instanceof ShulkerBoxBlockEntity box && !box.isEmpty())
			stack.applyComponents(box.collectComponents());
		return original.call(filtering, stack);
	}
}
