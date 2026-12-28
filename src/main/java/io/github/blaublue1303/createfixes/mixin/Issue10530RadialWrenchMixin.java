package io.github.blaublue1303.createfixes.mixin;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.simibubi.create.content.contraptions.wrench.RadialWrenchMenuSubmitPacket;
import com.simibubi.create.content.kinetics.transmission.sequencer.SequencedGearshiftBlock;
import com.simibubi.create.content.redstone.DirectedDirectionalBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;

/**
 * Fixes Create issue #10530 (the server trusts the wrench's rotation menu). A modified client could change any property of
 * any block at any distance, for example make TNT unstable. Now the server checks the distance and the right to build,
 * and only takes over the properties that rotate a block.
 */
@Mixin(value = RadialWrenchMenuSubmitPacket.class, remap = false)
public abstract class Issue10530RadialWrenchMixin {
	@Shadow @Final private BlockPos blockPos;

	@Inject(method = "handle", at = @At("HEAD"), cancellable = true)
	private void createfixes$checkPlayer(ServerPlayer player, CallbackInfo ci) {
		Level level = player.level();
		// The menu stays open while the player moves, so allow a little more than the normal reach.
		if (player.isSpectator() || !player.mayBuild() || !level.isLoaded(blockPos)
			|| !player.canInteractWithBlock(blockPos, 4) || !level.mayInteract(player, blockPos))
			ci.cancel();
	}

	@WrapOperation(method = "handle", at = @At(value = "INVOKE",
		target = "Lnet/minecraft/world/level/block/Block;updateFromNeighbourShapes(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/LevelAccessor;Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;"))
	private BlockState createfixes$onlyRotate(BlockState requested, LevelAccessor level, BlockPos pos, Operation<BlockState> original) {
		BlockState allowed = level.getBlockState(pos);
		for (Property<?> property : requested.getProperties())
			if (createfixes$isRotation(property))
				allowed = createfixes$copy(requested, allowed, property);
		return original.call(allowed, level, pos);
	}

	@Unique
	private static boolean createfixes$isRotation(Property<?> property) {
		Class<?> type = property.getValueClass();
		return type == Direction.class || type == Direction.Axis.class || property == DirectedDirectionalBlock.TARGET
			|| property == SequencedGearshiftBlock.VERTICAL;
	}

	@Unique
	private static <T extends Comparable<T>> BlockState createfixes$copy(BlockState from, BlockState to, Property<T> property) {
		return to.hasProperty(property) ? to.setValue(property, from.getValue(property)) : to;
	}
}
