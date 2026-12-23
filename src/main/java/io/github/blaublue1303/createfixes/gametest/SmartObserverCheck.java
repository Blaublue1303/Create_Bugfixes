package io.github.blaublue1303.createfixes.gametest;

import java.util.List;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllDataComponents;
import com.simibubi.create.AllItems;
import com.simibubi.create.content.redstone.DirectedDirectionalBlock;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringBehaviour;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** Create #10026, see {@code FixBehaviourGameTests.smartObserverSeesShulkerContent}. */
final class SmartObserverCheck {
	private SmartObserverCheck() {}

	static void run(GameTestHelper helper, BlockPos pos) {
		ItemStack shulker = new ItemStack(Items.SHULKER_BOX);
		shulker.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(List.of(new ItemStack(Items.DIAMOND, 3))));
		ItemStack filter = AllItems.FILTER.asStack();
		filter.set(AllDataComponents.FILTER_ITEMS, ItemContainerContents.fromItems(List.of(shulker)));
		filter.set(AllDataComponents.FILTER_ITEMS_RESPECT_NBT, true);

		helper.setBlock(pos.north(), Blocks.SHULKER_BOX);
		((ShulkerBoxBlockEntity) helper.getBlockEntity(pos.north())).setItem(0, new ItemStack(Items.DIAMOND, 3));
		helper.setBlock(pos, AllBlocks.SMART_OBSERVER.getDefaultState()
			.setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.NORTH)
			.setValue(DirectedDirectionalBlock.TARGET, AttachFace.WALL));
		helper.runAfterDelay(2, () -> {
			FilteringBehaviour filtering = BlockEntityBehaviour.get(helper.getLevel(), helper.absolutePos(pos), FilteringBehaviour.TYPE);
			filtering.setFilter(filter);
		});
		helper.succeedWhen(() -> helper.assertBlockProperty(pos, BlockStateProperties.POWERED, true));
	}
}
