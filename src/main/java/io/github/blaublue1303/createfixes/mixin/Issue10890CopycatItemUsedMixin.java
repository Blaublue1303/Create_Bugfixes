package io.github.blaublue1303.createfixes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalIntRef;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import com.simibubi.create.content.decoration.copycat.CopycatBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Fixes Create issue #10890 (filling a Copycat does not count as using the item).
 *
 * <p>{@link CopycatBlock} uses up the material with {@code stack.shrink(1)} but never awards
 * {@link Stats#ITEM_USED}. Vanilla blocks that consume the held item (composter, cauldron) award
 * it themselves, and auto-refill mods such as Inventory Tweaks rely on that stat to tell a used-up
 * stack from one that was moved away.
 *
 * <p>The shrink happens inside a lambda, so instead of hooking it directly this mixin remembers the
 * held stack's count at the start of the method and awards the stat once if it went down. That also
 * covers the Copycat Panel and Step, which call {@code super.useItemOn}.
 */
@Mixin(value = CopycatBlock.class, remap = false)
public abstract class Issue10890CopycatItemUsedMixin {

	@Inject(method = "useItemOn", at = @At("HEAD"))
	private void createfixes$rememberHeldItem(ItemStack stack, BlockState state, Level level, BlockPos pos,
		Player player, InteractionHand hand, BlockHitResult hitResult,
		CallbackInfoReturnable<ItemInteractionResult> cir,
		@Share("countBefore") LocalIntRef countBefore, @Share("itemBefore") LocalRef<Item> itemBefore) {
		countBefore.set(stack.getCount());
		itemBefore.set(stack.getItem());
	}

	@Inject(method = "useItemOn", at = @At("RETURN"))
	private void createfixes$awardItemUsed(ItemStack stack, BlockState state, Level level, BlockPos pos,
		Player player, InteractionHand hand, BlockHitResult hitResult,
		CallbackInfoReturnable<ItemInteractionResult> cir,
		@Share("countBefore") LocalIntRef countBefore, @Share("itemBefore") LocalRef<Item> itemBefore) {
		if (player == null || level.isClientSide())
			return;
		createfixes$award(player, stack, countBefore.get(), itemBefore.get());
	}

	@Inject(method = "setPlacedBy", at = @At("HEAD"))
	private void createfixes$rememberOffhandItem(Level level, BlockPos pos, BlockState state, LivingEntity placer,
		ItemStack placedStack, CallbackInfo ci,
		@Share("offhandStack") LocalRef<ItemStack> offhandStack, @Share("countBefore") LocalIntRef countBefore,
		@Share("itemBefore") LocalRef<Item> itemBefore) {
		if (placer == null)
			return;
		ItemStack offhand = placer.getItemInHand(InteractionHand.OFF_HAND);
		offhandStack.set(offhand);
		countBefore.set(offhand.getCount());
		itemBefore.set(offhand.getItem());
	}

	@Inject(method = "setPlacedBy", at = @At("RETURN"))
	private void createfixes$awardOffhandUsed(Level level, BlockPos pos, BlockState state, LivingEntity placer,
		ItemStack placedStack, CallbackInfo ci,
		@Share("offhandStack") LocalRef<ItemStack> offhandStack, @Share("countBefore") LocalIntRef countBefore,
		@Share("itemBefore") LocalRef<Item> itemBefore) {
		if (!(placer instanceof Player player) || level.isClientSide() || offhandStack.get() == null)
			return;
		createfixes$award(player, offhandStack.get(), countBefore.get(), itemBefore.get());
	}

	@org.spongepowered.asm.mixin.Unique
	private static void createfixes$award(Player player, ItemStack stack, int countBefore, Item itemBefore) {
		if (itemBefore == null || itemBefore == Items.AIR)
			return;
		if (stack.getCount() >= countBefore)
			return;
		player.awardStat(Stats.ITEM_USED.get(itemBefore));
	}
}
