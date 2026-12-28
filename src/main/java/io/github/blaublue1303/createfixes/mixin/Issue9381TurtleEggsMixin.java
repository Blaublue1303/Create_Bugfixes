package io.github.blaublue1303.createfixes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.simibubi.create.content.kinetics.deployer.DeployerHandler;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.TurtleEggBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Fixes Create issue #9381 (a Deployer breaks all Turtle Eggs at once and drops only one). A player breaks one egg after
 * the other. Now the Deployer leaves the remaining eggs, too.
 */
@Mixin(value = DeployerHandler.class, remap = false)
public abstract class Issue9381TurtleEggsMixin {
	@WrapOperation(method = "tryHarvestBlock", at = @At(value = "INVOKE",
		target = "Lnet/minecraft/world/level/block/state/BlockState;spawnAfterBreak(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/item/ItemStack;Z)V"))
	private static void createfixes$leaveOtherEggs(BlockState state, ServerLevel level, BlockPos pos, ItemStack tool,
		boolean dropExperience, Operation<Void> original) {
		original.call(state, level, pos, tool, dropExperience);
		if (state.getBlock() instanceof TurtleEggBlock && state.getValue(TurtleEggBlock.EGGS) > 1)
			level.setBlock(pos, state.setValue(TurtleEggBlock.EGGS, state.getValue(TurtleEggBlock.EGGS) - 1), Block.UPDATE_CLIENTS);
	}
}
