package io.github.blaublue1303.createfixes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.simibubi.create.foundation.utility.BlockHelper;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.IceBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;

/**
 * Fixes Create issue #10459 (drilled ice leaves no water with the game rule doTileDrops off). Create only turned the ice
 * into water together with its drops. Now it does that without drops as well, like the normal game.
 */
@Mixin(value = BlockHelper.class, remap = false)
public abstract class Issue10459IceWithoutDropsMixin {
	@WrapOperation(method = "destroyBlockAs", at = @At(value = "INVOKE",
		target = "Lnet/minecraft/world/level/material/FluidState;createLegacyBlock()Lnet/minecraft/world/level/block/state/BlockState;"))
	private static BlockState createfixes$meltIce(FluidState fluid, Operation<BlockState> original,
		@Local(argsOnly = true) Level level, @Local(argsOnly = true) BlockPos pos, @Local(argsOnly = true) ItemStack usedTool) {
		if (fluid.isEmpty() && !level.isClientSide && !level.restoringBlockSnapshots
			&& !level.getGameRules().getBoolean(GameRules.RULE_DOBLOCKDROPS)
			&& level.getBlockState(pos).getBlock() instanceof IceBlock && !level.dimensionType().ultraWarm()
			&& usedTool.getEnchantmentLevel(level.registryAccess().registryOrThrow(Registries.ENCHANTMENT)
				.getHolderOrThrow(Enchantments.SILK_TOUCH)) == 0) {
			BlockState below = level.getBlockState(pos.below());
			if (below.blocksMotion() || below.liquid())
				return IceBlock.meltsInto();
		}
		return original.call(fluid);
	}
}
