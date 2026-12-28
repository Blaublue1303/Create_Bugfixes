package io.github.blaublue1303.createfixes.mixin;

import java.util.Map;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.simibubi.create.content.logistics.packagePort.postbox.PostboxBlockEntity;
import com.simibubi.create.content.trains.signal.SingleBlockEntityEdgePoint;
import com.simibubi.create.content.trains.station.GlobalStation;

import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

/**
 * Fixes Create issue #9799 (packages can be duplicated by moving a Postbox). A station keeps a copy of the content of
 * its Postboxes for unloaded chunks. When a Postbox was moved by a contraption, the station kept that copy and trains
 * picked it up as well. Now a station forgets a Postbox whose place is loaded, but empty. A Postbox that comes back
 * registers itself again.
 */
@Mixin(value = GlobalStation.class, remap = false)
public abstract class Issue9799MovedPostboxMixin extends SingleBlockEntityEdgePoint {
	@Shadow public Map<BlockPos, ?> connectedPorts;

	@Inject(method = "runMailTransfer", at = @At("HEAD"))
	private void createfixes$forgetMovedPostboxes(CallbackInfo ci) {
		if (connectedPorts.isEmpty())
			return;
		MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
		Level level = server == null ? null : server.getLevel(getBlockEntityDimension());
		if (level != null)
			connectedPorts.keySet().removeIf(pos -> level.isLoaded(pos) && !(level.getBlockEntity(pos) instanceof PostboxBlockEntity));
	}
}
