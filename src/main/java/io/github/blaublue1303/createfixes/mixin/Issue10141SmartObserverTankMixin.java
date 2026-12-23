package io.github.blaublue1303.createfixes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.simibubi.create.content.redstone.smartObserver.SmartObserverBlock;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.inventory.TankManipulationBehaviour;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Fixes a crash of the Smart Observer (Create PR #10141): it was told about changes of an observed inventory, but
 * not of an observed tank. After a cauldron was replaced it still read the old one.
 */
@Mixin(value = SmartObserverBlock.class, remap = false)
public abstract class Issue10141SmartObserverTankMixin {
	@Inject(method = "neighborChanged", at = @At("TAIL"))
	private void createfixes$refreshTank(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos,
		boolean isMoving, CallbackInfo ci) {
		TankManipulationBehaviour tank = BlockEntityBehaviour.get(level, pos, TankManipulationBehaviour.OBSERVE);
		if (tank != null)
			tank.onNeighborChanged(fromPos);
	}
}
