package io.github.blaublue1303.createfixes.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.simibubi.create.content.redstone.thresholdSwitch.ThresholdSwitchBlockEntity;
import com.simibubi.create.content.redstone.thresholdSwitch.ThresholdSwitchScreen;
import com.simibubi.create.foundation.gui.widget.ScrollInput;
import com.simibubi.create.foundation.gui.widget.SelectionScrollInput;

/**
 * Fixes Create issue #7583 (Threshold Switch resets to 1 item / 1 stack, and the screen can crash,
 * when the observed inventory is missing, e.g. a broken chest or a disconnected Portable Storage
 * Interface).
 *
 * <p>Without a target the block entity reports a min/max of -1. The screen still clamps both
 * thresholds into that empty range every tick and sends the result to the server, which
 * overwrites the player's settings. Here the clamping is skipped while there is no valid range;
 * the inputs keep their values and are hidden as before.
 */
@Mixin(value = ThresholdSwitchScreen.class, remap = false)
public abstract class ThresholdSwitchScreenMixin {

	@Shadow private ScrollInput offBelow;
	@Shadow private ScrollInput onAbove;
	@Shadow private SelectionScrollInput inStacks;
	@Shadow private ThresholdSwitchBlockEntity blockEntity;

	@Inject(method = "updateInputBoxes", at = @At("HEAD"), cancellable = true)
	private void createfixes$keepThresholdsWithoutTarget(CallbackInfo ci) {
		if (blockEntity.currentMaxLevel > blockEntity.currentMinLevel)
			return;

		boolean forItems = blockEntity.getTypeOfCurrentTarget() == ThresholdSwitchBlockEntity.ThresholdType.ITEM;
		inStacks.active = inStacks.visible = forItems;
		onAbove.visible = false;
		offBelow.visible = false;
		ci.cancel();
	}
}
