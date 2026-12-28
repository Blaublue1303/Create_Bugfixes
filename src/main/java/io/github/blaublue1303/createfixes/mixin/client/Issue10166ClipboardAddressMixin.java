package io.github.blaublue1303.createfixes.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.simibubi.create.content.logistics.AddressEditBoxHelper;
import com.simibubi.create.foundation.utility.TickBasedCache;

/**
 * Fixes Create issue #10166 (on servers, addresses of Clipboards far away are suggested). The list of nearby Clipboards
 * forgets entries after one second, but measured that second with the clock of the server, which stands still in a
 * client that is connected to a server. Now it uses the clock of the client.
 */
@Mixin(value = AddressEditBoxHelper.class, remap = false)
public abstract class Issue10166ClipboardAddressMixin {
	@WrapOperation(method = "<clinit>", at = @At(value = "NEW", target = "(IZ)Lcom/simibubi/create/foundation/utility/TickBasedCache;"))
	private static TickBasedCache<?, ?> createfixes$useClientClock(int ticks, boolean resetOnAccess,
		Operation<TickBasedCache<?, ?>> original) {
		return new TickBasedCache<>(ticks, resetOnAccess, true);
	}
}
