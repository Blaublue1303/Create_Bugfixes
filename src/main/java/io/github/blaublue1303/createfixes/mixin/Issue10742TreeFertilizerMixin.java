package io.github.blaublue1303.createfixes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.simibubi.create.content.equipment.TreeFertilizerItem;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Fixes the Tree Fertilizer giving the sapling back (Create PR #10742). Since Create 6.0.9 every block in the way
 * of the tree is broken with drops, also the saplings the tree grows from. Blocks that a normally growing
 * tree replaces silently do not drop either.
 */
@Mixin(value = TreeFertilizerItem.class, remap = false)
public abstract class Issue10742TreeFertilizerMixin {
	@WrapOperation(method = "useOn", at = @At(value = "INVOKE",
		target = "Lnet/minecraft/world/level/Level;destroyBlock(Lnet/minecraft/core/BlockPos;Z)Z"))
	private boolean createfixes$keepSaplingsFromDropping(Level level, BlockPos pos, boolean drop, Operation<Boolean> original,
		UseOnContext context) {
		BlockState old = level.getBlockState(pos);
		// The clicked sapling may already be replaced by the trunk, so the tag is checked instead of the block.
		boolean replacedByTree = old.is(BlockTags.SAPLINGS)
			|| old.is(BlockTags.REPLACEABLE_BY_TREES)
			|| old.is(BlockTags.MANGROVE_ROOTS_CAN_GROW_THROUGH)
			|| old.is(BlockTags.MANGROVE_LOGS_CAN_GROW_THROUGH);
		return original.call(level, pos, drop && !replacedByTree);
	}
}
