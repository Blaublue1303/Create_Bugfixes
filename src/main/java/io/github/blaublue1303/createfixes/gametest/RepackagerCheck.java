package io.github.blaublue1303.createfixes.gametest;

import java.util.List;

import com.simibubi.create.content.logistics.BigItemStack;
import com.simibubi.create.content.logistics.box.PackageItem;
import com.simibubi.create.content.logistics.packager.repackager.PackageRepackageHelper;
import com.simibubi.create.content.logistics.stockTicker.PackageOrder;
import com.simibubi.create.content.logistics.stockTicker.PackageOrderWithCrafts;

import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Create #8082 / #8600 / #10482, see {@code CreateFixesGameTests.repackagerKeepsItemCount}. */
final class RepackagerCheck {
	private RepackagerCheck() {}

	static void run(GameTestHelper helper) {
		List<BigItemStack> ironPattern = List.of(new BigItemStack(new ItemStack(Items.IRON_INGOT), 1),
			new BigItemStack(new ItemStack(Items.IRON_INGOT), 1), new BigItemStack(new ItemStack(Items.IRON_INGOT), 1),
			new BigItemStack(new ItemStack(Items.IRON_INGOT), 1));
		List<BigItemStack> goldPattern = List.of(new BigItemStack(new ItemStack(Items.GOLD_INGOT), 1),
			new BigItemStack(new ItemStack(Items.GOLD_INGOT), 1));
		PackageOrderWithCrafts order = new PackageOrderWithCrafts(PackageOrder.empty(), List.of(
			new PackageOrderWithCrafts.CraftingEntry(new PackageOrder(ironPattern), 1),
			new PackageOrderWithCrafts.CraftingEntry(new PackageOrder(goldPattern), 1)));

		// two Stock Links: the first package carries the recipes, the second only items
		ItemStack first = PackageItem.containing(List.of(new ItemStack(Items.IRON_INGOT, 4)));
		PackageItem.setOrder(first, 4711, 0, false, 0, true, order);
		ItemStack second = PackageItem.containing(List.of(new ItemStack(Items.GOLD_INGOT, 1)));
		PackageItem.setOrder(second, 4711, 1, true, 0, true, null);

		PackageRepackageHelper repackager = new PackageRepackageHelper();
		repackager.addPackageFragment(first);
		int orderId = repackager.addPackageFragment(second);
		if (orderId != 4711) {
			helper.fail("Order was not recognised as complete");
			return;
		}
		int iron = 0, gold = 0;
		for (BigItemStack box : repackager.repack(orderId, helper.getLevel().getRandom())) {
			// the Packager sends a queued box at least once, even with count 0
			int copies = Math.max(1, box.count);
			for (int slot = 0; slot < PackageItem.SLOTS; slot++) {
				ItemStack stack = PackageItem.getContents(box.stack).getStackInSlot(slot);
				if (stack.is(Items.IRON_INGOT))
					iron += stack.getCount() * copies;
				if (stack.is(Items.GOLD_INGOT))
					gold += stack.getCount() * copies;
			}
		}
		helper.assertTrue(iron == 4, "Expected 4 iron after repacking, got " + iron);
		helper.assertTrue(gold == 1, "Expected 1 gold after repacking, got " + gold);
		helper.succeed();
	}
}
