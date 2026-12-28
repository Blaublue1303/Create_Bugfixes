package io.github.blaublue1303.createfixes.mixin;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.simibubi.create.content.kinetics.chainConveyor.ChainConveyorBlockEntity;
import com.simibubi.create.content.kinetics.chainConveyor.ChainConveyorConnectionPacket;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;

/**
 * Fixes Create issues #9302 and #9765 (duplicated chains). The server gave the chains back for every click, even if
 * the connection was already gone, so clicking quickly multiplied them. In the same way, connecting two conveyors
 * that are already connected took chains for nothing. Now the server ignores both.
 */
@Mixin(value = ChainConveyorConnectionPacket.class, remap = false)
public abstract class Issue9302ChainConnectionMixin {
	@Shadow @Final private BlockPos targetPos;
	@Shadow @Final private boolean connect;

	@Inject(method = "applySettings(Lnet/minecraft/server/level/ServerPlayer;Lcom/simibubi/create/content/kinetics/chainConveyor/ChainConveyorBlockEntity;)V",
		at = @At("HEAD"), cancellable = true)
	private void createfixes$onlyRealChanges(ServerPlayer player, ChainConveyorBlockEntity be, CallbackInfo ci) {
		if (connect == be.connections.contains(targetPos.subtract(be.getBlockPos())))
			ci.cancel();
	}
}
