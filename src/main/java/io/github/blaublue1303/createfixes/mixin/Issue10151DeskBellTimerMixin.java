package io.github.blaublue1303.createfixes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.simibubi.create.content.redstone.deskBell.DeskBellBlockEntity;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;

/**
 * Fixes Desk Bells that stay pressed (and powered) for good when the world is saved while they ring (Create
 * PR #10151): the remaining time was not saved. Uses the same key as Create's own fix.
 */
@Mixin(value = DeskBellBlockEntity.class, remap = false)
public abstract class Issue10151DeskBellTimerMixin {
	@Shadow int blockStateTimer;

	@Inject(method = "write", at = @At("TAIL"))
	private void createfixes$saveTimer(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket, CallbackInfo ci) {
		tag.putInt("Timer", blockStateTimer);
	}

	@Inject(method = "read", at = @At("TAIL"))
	private void createfixes$loadTimer(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket, CallbackInfo ci) {
		if (!clientPacket)
			blockStateTimer = tag.getInt("Timer");
	}
}
