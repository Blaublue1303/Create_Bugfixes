package io.github.blaublue1303.createfixes.gametest;

import com.simibubi.create.AllDataComponents;
import com.simibubi.create.AllItems;
import com.simibubi.create.content.equipment.toolbox.ToolboxInventory;
import com.simibubi.create.content.logistics.filter.AttributeFilterWhitelistMode;
import com.simibubi.create.content.logistics.filter.FilterItemStack;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Checks for bugs that only newer Create versions have. Only loaded there, see {@link FixBehaviourGameTests}. */
final class NewerCreateChecks {
	private NewerCreateChecks() {}

	/** Create #10843 / #9294. */
	static void emptyFilters(GameTestHelper helper) {
		ItemStack stone = new ItemStack(Items.STONE);
		ItemStack denyList = AllItems.FILTER.asStack();
		denyList.set(AllDataComponents.FILTER_ITEMS_BLACKLIST, true);
		helper.assertTrue(FilterItemStack.of(denyList).test(helper.getLevel(), stone), "An empty deny list blocks stone");

		ItemStack denyAttributes = AllItems.ATTRIBUTE_FILTER.asStack();
		denyAttributes.set(AllDataComponents.ATTRIBUTE_FILTER_WHITELIST_MODE, AttributeFilterWhitelistMode.BLACKLIST);
		helper.assertTrue(FilterItemStack.of(denyAttributes).test(helper.getLevel(), stone), "An empty attribute deny list blocks stone");
	}

	/** Create #8761. */
	static void toolboxes(GameTestHelper helper) {
		ToolboxInventory a = new ToolboxInventory(null);
		ToolboxInventory b = new ToolboxInventory(null);
		a.setStackInSlot(0, new ItemStack(Items.STONE, 5));
		b.setStackInSlot(0, new ItemStack(Items.STONE, 5));
		helper.assertTrue(a.equals(b) && a.hashCode() == b.hashCode(), "Toolboxes with the same content are not equal");
		b.setStackInSlot(0, new ItemStack(Items.STONE, 6));
		helper.assertTrue(!a.equals(b), "Toolboxes with different content are equal");
	}

	/** Create #10742. */
	static void treeFertilizer(GameTestHelper helper) {
		BlockPos sapling = new BlockPos(1, 1, 1);
		helper.setBlock(sapling.below(), Blocks.DIRT);
		helper.setBlock(sapling, Blocks.OAK_SAPLING);
		BlockPos pos = helper.absolutePos(sapling);
		ItemStack fertilizer = AllItems.TREE_FERTILIZER.asStack();
		fertilizer.useOn(new UseOnContext(helper.getLevel(), null, InteractionHand.MAIN_HAND, fertilizer,
			new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false)));
		helper.assertBlockPresent(Blocks.OAK_LOG, sapling);
		helper.assertTrue(FixBehaviourGameTests.dropped(helper, new ItemStack(Items.OAK_SAPLING)) == 0, "The sapling was given back");
	}

	/** Create #10218: with a distance of 0 there must still be an axis, or the game crashes later. */
	static void collision(GameTestHelper helper) throws ReflectiveOperationException {
		Class<?> type = Class.forName("com.simibubi.create.foundation.collision.ContinuousOBBCollider$ContinuousSeparationManifold");
		var constructor = type.getDeclaredConstructor(Vec3.class);
		constructor.setAccessible(true);
		Object manifold = constructor.newInstance(new Vec3(0, 1, 0));
		var separation = type.getDeclaredField("separation");
		separation.setAccessible(true);
		separation.setDouble(manifold, Double.MAX_VALUE);
		var separate = type.getDeclaredMethod("separate", Vec3.class, double.class, double.class, double.class, double.class, boolean.class);
		separate.setAccessible(true);
		separate.invoke(manifold, new Vec3(1, 0, 0), 0.0, 0.5, 0.5, 0.0, true);
		var axis = type.getDeclaredField("axis");
		axis.setAccessible(true);
		helper.assertTrue(axis.get(manifold) != null, "No axis was chosen");
	}
}
