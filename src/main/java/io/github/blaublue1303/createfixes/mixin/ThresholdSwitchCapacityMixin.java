package io.github.blaublue1303.createfixes.mixin;

import java.util.List;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import com.simibubi.create.compat.thresholdSwitch.ThresholdSwitchCompat;
import com.simibubi.create.content.redstone.thresholdSwitch.ThresholdSwitchBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.inventory.InvManipulationBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.inventory.TankManipulationBehaviour;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.items.IItemHandler;

/**
 * Fixes Create issues #7688, #9489 and #9490 (Threshold Switch and non-64 stackables).
 *
 * <p>Create 6.0.10 sizes each slot by the max stack size of the item currently in it.
 * A chest full of ender pearls therefore reports a capacity of 27 * 16, which
 * <ul>
 *   <li>shows a wrong maximum (#7688),</li>
 *   <li>makes the screen clamp and permanently overwrite the configured thresholds (#9489),</li>
 *   <li>makes "Stacks" mode count groups of 64 items instead of real stacks (#9490).</li>
 * </ul>
 *
 * <p>This mixin recomputes the values for plain item inventories right before Create clamps them:
 * every slot always counts with its full capacity ({@code min(64, slotLimit)}), so the maximum no
 * longer depends on what is inside. In "Stacks" mode each item counts as its share of a full
 * stack, so 16 ender pearls or 1 sword fill exactly one stack.
 *
 * <p>Inventories handled by Create's storage compat (Functional Storage, Sophisticated Storage,
 * Storage Drawers), custom observables and fluid tanks are left untouched.
 */
@Mixin(value = ThresholdSwitchBlockEntity.class, remap = false)
public abstract class ThresholdSwitchCapacityMixin {

	@Shadow public int currentLevel;
	@Shadow public int currentMaxLevel;
	@Shadow public boolean inStacks;

	@Shadow private FilteringBehaviour filtering;
	@Shadow private InvManipulationBehaviour observedInventory;
	@Shadow private TankManipulationBehaviour observedTank;
	@Shadow @Final private static List<ThresholdSwitchCompat> COMPAT;

	@Shadow
	private net.minecraft.core.BlockPos getTargetPos() {
		throw new AssertionError();
	}

	/** True when Create just re-counted the item inventory during this update. */
	@Unique
	private boolean createfixes$recounted;

	@Inject(
		method = "updateCurrentLevel",
		at = @At(
			value = "INVOKE",
			target = "Lcom/simibubi/create/foundation/blockEntity/behaviour/inventory/VersionedInventoryTrackerBehaviour;awaitNewVersion(Lnet/neoforged/neoforge/items/IItemHandler;)V"
		)
	)
	private void createfixes$markRecount(CallbackInfo ci) {
		createfixes$recounted = true;
	}

	/**
	 * Wraps Create's {@code currentLevel = Mth.clamp(currentLevel, currentMinLevel, currentMaxLevel)}. The arguments
	 * are already on the stack when the call happens, so the recounted values have to be passed in here; a plain
	 * {@code @Inject} before the call would only change the maximum, not the level.
	 */
	@WrapOperation(
		method = "updateCurrentLevel",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/util/Mth;clamp(III)I", ordinal = 0)
	)
	private int createfixes$clampRecounted(int value, int min, int max, Operation<Integer> original) {
		createfixes$recountItems();
		// Untouched fields still hold Create's own values, so this is the original call in that case.
		return original.call(currentLevel, min, currentMaxLevel);
	}

	@Unique
	private void createfixes$recountItems() {
		if (!createfixes$recounted)
			return;
		createfixes$recounted = false;

		if (observedTank.hasInventory() || !observedInventory.hasInventory())
			return;

		BlockEntity self = (BlockEntity) (Object) this;
		BlockEntity target = self.getLevel().getBlockEntity(getTargetPos());
		for (ThresholdSwitchCompat compat : COMPAT)
			if (compat.isFromThisMod(target))
				return;

		IItemHandler inv = observedInventory.getInventory();
		long level = 0;
		long max = 0;

		for (int slot = 0; slot < inv.getSlots(); slot++) {
			int space = Math.min(64, inv.getSlotLimit(slot));
			if (space <= 0)
				continue;
			max += space;

			ItemStack stack = inv.getStackInSlot(slot);
			if (stack.isEmpty() || !filtering.test(stack))
				continue;

			if (inStacks) {
				int stackSize = Math.max(1, Math.min(stack.getMaxStackSize(), space));
				level += (long) stack.getCount() * space / stackSize;
			} else {
				level += stack.getCount();
			}
		}

		currentMaxLevel = (int) Math.min(Integer.MAX_VALUE, max);
		currentLevel = (int) Math.min(Integer.MAX_VALUE, level);
	}
}
