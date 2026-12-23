package io.github.blaublue1303.createfixes.gametest;

import java.util.ArrayList;
import java.util.List;

import com.simibubi.create.impl.unpacking.DefaultUnpackingHandler;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;

/** Create #10747: what does not fit when a package is unpacked is dropped, not deleted. */
final class UnpackingCheck {
	private UnpackingCheck() {}

	static void run(GameTestHelper helper, BlockPos chestPos) {
		helper.setBlock(chestPos, Blocks.CHEST);
		ChestBlockEntity chest = (ChestBlockEntity) helper.getBlockEntity(chestPos);
		for (int slot = 0; slot < chest.getContainerSize(); slot++)
			chest.setItem(slot, new ItemStack(Items.STONE, 64));
		BlockPos pos = helper.absolutePos(chestPos);
		// The same call as the Packager makes after a check that wrongly said "everything fits".
		DefaultUnpackingHandler.INSTANCE.unpack(helper.getLevel(), pos, helper.getLevel().getBlockState(pos), Direction.UP,
			new ArrayList<>(List.of(new ItemStack(Items.IRON_INGOT, 5))), null, false);
		int iron = FixBehaviourGameTests.dropped(helper, new ItemStack(Items.IRON_INGOT));
		helper.assertTrue(iron == 5, "Expected 5 iron on the ground, found " + iron);
	}
}
