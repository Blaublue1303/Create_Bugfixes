package io.github.blaublue1303.createfixes.gametest;

import java.util.List;
import java.util.UUID;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.logistics.BigItemStack;
import com.simibubi.create.content.logistics.packager.PackagerBlock;
import com.simibubi.create.content.logistics.packager.PackagingRequest;
import com.simibubi.create.content.logistics.packagerLink.LogisticallyLinkedBehaviour;
import com.simibubi.create.content.logistics.packagerLink.LogisticsManager;
import com.simibubi.create.content.logistics.packagerLink.PackagerLinkBlockEntity;
import com.simibubi.create.content.logistics.stockTicker.PackageOrderWithCrafts;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/**
 * Orders with the same item in several slots (Create #10054). In a class of its own because the order class only
 * exists since Create 6.0.3.
 */
final class RepeatedItemsCheck {
	private RepeatedItemsCheck() {}

	/** Two Packagers with 10 iron each get an order for 8 + 8 iron. */
	static void run(GameTestHelper helper) {
		ItemStack iron = new ItemStack(Items.IRON_INGOT);
		UUID network = UUID.randomUUID();
		for (int z = 0; z <= 2; z += 2) {
			helper.setBlock(new BlockPos(0, 1, z), Blocks.CHEST);
			((ChestBlockEntity) helper.getBlockEntity(new BlockPos(0, 1, z))).setItem(0, iron.copyWithCount(10));
			helper.setBlock(new BlockPos(1, 1, z), AllBlocks.PACKAGER.getDefaultState().setValue(PackagerBlock.FACING, Direction.EAST));
			helper.setBlock(new BlockPos(1, 2, z), AllBlocks.STOCK_LINK.getDefaultState()
				.setValue(BlockStateProperties.ATTACH_FACE, AttachFace.FLOOR));
		}
		helper.runAfterDelay(20, () -> {
			for (int z = 0; z <= 2; z += 2) {
				LogisticallyLinkedBehaviour link = ((PackagerLinkBlockEntity) helper.getBlockEntity(new BlockPos(1, 2, z))).behaviour;
				link.freqId = network;
				LogisticallyLinkedBehaviour.keepAlive(link);
			}
			var requests = LogisticsManager.findPackagersForRequest(network,
				PackageOrderWithCrafts.simple(List.of(new BigItemStack(iron.copy(), 8), new BigItemStack(iron.copy(), 8))), null, "test");
			int total = requests.values().stream().mapToInt(PackagingRequest::getCount).sum();
			helper.assertTrue(total == 16, "16 iron ordered, " + total + " requested");
			requests.asMap().forEach((packager, list) -> {
				int sum = list.stream().mapToInt(PackagingRequest::getCount).sum();
				helper.assertTrue(sum <= 10, "A Packager with 10 iron should send " + sum);
			});
			helper.succeed();
		});
	}
}
