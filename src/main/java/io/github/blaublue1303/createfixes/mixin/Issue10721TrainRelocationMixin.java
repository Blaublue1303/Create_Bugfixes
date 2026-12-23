package io.github.blaublue1303.createfixes.mixin;

import java.util.UUID;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.simibubi.create.Create;
import com.simibubi.create.content.trains.entity.TrainRelocationPacket;

import io.github.blaublue1303.createfixes.CreateFixes;
import net.minecraft.server.level.ServerPlayer;

/**
 * Fixes a server error when a player moves a train that no longer exists (Create PR #10721): the warning about the
 * missing train read the id from the missing train.
 */
@Mixin(value = TrainRelocationPacket.class, remap = false)
public abstract class Issue10721TrainRelocationMixin {
	@Inject(method = "handle", at = @At("HEAD"), cancellable = true)
	private void createfixes$trainIsGone(ServerPlayer sender, CallbackInfo ci) {
		UUID id = ((TrainRelocationPacket) (Object) this).trainId();
		if (Create.RAILWAYS.trains.get(id) != null)
			return;
		CreateFixes.LOGGER.warn("{} could not relocate Train {}: not present on server", sender.getName().getString(), id);
		ci.cancel();
	}
}
