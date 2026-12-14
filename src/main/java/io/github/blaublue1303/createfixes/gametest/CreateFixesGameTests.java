package io.github.blaublue1303.createfixes.gametest;

import java.util.List;
import java.util.UUID;

import com.mojang.authlib.GameProfile;

import com.simibubi.create.AllBlockEntityTypes;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.api.contraption.transformable.MovedBlockTransformerRegistries;
import com.simibubi.create.content.logistics.BigItemStack;
import com.simibubi.create.content.logistics.box.PackageItem;
import com.simibubi.create.content.logistics.packager.repackager.PackageRepackageHelper;
import com.simibubi.create.content.logistics.stockTicker.PackageOrder;
import com.simibubi.create.content.logistics.stockTicker.PackageOrderWithCrafts;
import com.simibubi.create.content.contraptions.StructureTransform;
import com.simibubi.create.content.logistics.tunnel.BrassTunnelBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.SidedFilteringBehaviour;

import io.github.blaublue1303.createfixes.CreateFixes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * Automatic checks that run in CI on a headless game-test server ({@code ./gradlew runGameTestServer}).
 *
 * <p>They only run when the namespace {@code createfixes} is enabled for game tests, so they do
 * nothing in a normal game. Mit KI-Unterstuetzung (Claude von Anthropic) erstellt.
 */
@GameTestHolder(CreateFixes.MOD_ID)
@PrefixGameTestTemplate(false)
public final class CreateFixesGameTests {

	private static final String EMPTY = "empty";

	/** Loads every class a mixin targets; a mixin that no longer fits Create fails here. */
	private static final List<String> MIXIN_TARGETS = List.of(
		"com.simibubi.create.content.redstone.thresholdSwitch.ThresholdSwitchBlockEntity",
		"com.simibubi.create.content.equipment.potatoCannon.PotatoProjectileEntity",
		"com.simibubi.create.content.contraptions.piston.PistonContraption",
		"com.simibubi.create.content.decoration.copycat.CopycatBlock",
		"com.simibubi.create.content.logistics.packagePort.frogport.FrogportBlockEntity"
	);

	private CreateFixesGameTests() {}

	@GameTest(template = EMPTY)
	public static void mixinsApply(GameTestHelper helper) {
		for (String target : MIXIN_TARGETS) {
			try {
				Class.forName(target);
			} catch (Throwable t) {
				helper.fail("Mixin target " + target + " failed to load: " + t);
				return;
			}
		}
		// Since injections are optional, a fix that no longer fits Create only shows up here.
		io.github.blaublue1303.createfixes.mixinplugin.CreateFixesMixinPlugin.verifyAll(CreateFixes.MIXIN_TARGETS);
		if (!io.github.blaublue1303.createfixes.mixinplugin.CreateFixesMixinPlugin.INACTIVE.isEmpty()) {
			helper.fail("Inactive fixes: " + io.github.blaublue1303.createfixes.mixinplugin.CreateFixesMixinPlugin.INACTIVE);
			return;
		}
		helper.succeed();
	}

	/** Create #10890: filling a Copycat awards Stats.ITEM_USED. */
	@GameTest(template = EMPTY)
	public static void copycatAwardsItemUsed(GameTestHelper helper) {
		BlockPos pos = new BlockPos(1, 1, 1);
		helper.setBlock(pos, AllBlocks.COPYCAT_PANEL.getDefaultState());

		// Not makeMockServerPlayerInLevel(): that joins the player list, and Create then tries to send
		// network packets to the mock connection and crashes the test server.
		ServerPlayer player = new ServerPlayer(helper.getLevel().getServer(), helper.getLevel(),
			new GameProfile(UUID.randomUUID(), "createfixes_test"), ClientInformation.createDefault());
		player.setPos(helper.absoluteVec(Vec3.atCenterOf(pos).add(0, 1, 0)));
		player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.STONE));
		int before = player.getStats().getValue(Stats.ITEM_USED.get(Items.STONE));

		helper.useBlock(pos, player);

		helper.assertTrue(player.getMainHandItem().isEmpty(), "Copycat did not take the stone");
		int after = player.getStats().getValue(Stats.ITEM_USED.get(Items.STONE));
		helper.assertTrue(after == before + 1, "ITEM_USED for stone should be " + (before + 1) + " but is " + after);
		helper.succeed();
	}

	/**
	 * Create #7688 / #9490: in "Stacks" mode 9 swords and 9 x 16 ender pearls are 18 of 27 stacks. Found by the
	 * showcase run: an earlier version of the fix only changed the maximum, Create still clamped the old item count.
	 */
	@GameTest(template = EMPTY, timeoutTicks = 100)
	public static void thresholdSwitchCountsRealStacks(GameTestHelper helper) {
		BlockPos chest = new BlockPos(1, 1, 1);
		BlockPos switchPos = chest.south();
		helper.setBlock(chest, Blocks.CHEST);
		helper.setBlock(switchPos, AllBlocks.THRESHOLD_SWITCH.getDefaultState()
			.setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.NORTH)
			.setValue(com.simibubi.create.content.redstone.DirectedDirectionalBlock.TARGET,
				net.minecraft.world.level.block.state.properties.AttachFace.WALL));
		helper.runAfterDelay(5, () -> {
			var sw = (com.simibubi.create.content.redstone.thresholdSwitch.ThresholdSwitchBlockEntity) helper.getBlockEntity(switchPos);
			sw.inStacks = true;
			var box = (net.minecraft.world.level.block.entity.ChestBlockEntity) helper.getBlockEntity(chest);
			for (int i = 0; i < 9; i++) {
				box.setItem(i, new ItemStack(Items.DIAMOND_SWORD));
				box.setItem(9 + i, new ItemStack(Items.ENDER_PEARL, 16));
			}
			box.setChanged();
			sw.updateCurrentLevel();
			helper.assertTrue(sw.currentMaxLevel == 27 * 64, "max should be 1728 but is " + sw.currentMaxLevel);
			helper.assertTrue(sw.currentLevel == 18 * 64, "level should be 1152 (18 stacks) but is " + sw.currentLevel);
			sw.inStacks = false;
			sw.updateCurrentLevel();
			helper.assertTrue(sw.currentLevel == 9 + 9 * 16, "items mode should count 153 items but is " + sw.currentLevel);
			helper.succeed();
		});
	}

	/** Create #9174: rotating a Brass Tunnel moves its side filters along. */
	@GameTest(template = EMPTY)
	public static void brassTunnelFiltersRotate(GameTestHelper helper) {
		helper.assertTrue(MovedBlockTransformerRegistries.BLOCK_ENTITY_TRANSFORMERS
			.get(AllBlockEntityTypes.BRASS_TUNNEL.get()) != null, "Brass Tunnel transformer is not registered");

		BlockPos pos = new BlockPos(1, 1, 1);
		helper.setBlock(pos.below(), Blocks.STONE);
		helper.setBlock(pos, AllBlocks.BRASS_TUNNEL.getDefaultState()
			.setValue(BlockStateProperties.HORIZONTAL_AXIS, Direction.Axis.X));

		helper.runAfterDelay(5, () -> {
			if (!(helper.getBlockEntity(pos) instanceof BrassTunnelBlockEntity tunnel)) {
				helper.fail("No Brass Tunnel block entity");
				return;
			}
			helper.assertTrue(tunnel.sides.contains(Direction.EAST), "Straight X tunnel should have an east side, has " + tunnel.sides);
			SidedFilteringBehaviour filtering = (SidedFilteringBehaviour) tunnel.getBehaviour(FilteringBehaviour.TYPE);
			filtering.setFilter(Direction.EAST, new ItemStack(Items.STONE));

			new StructureTransform(BlockPos.ZERO, Direction.Axis.Y, Rotation.CLOCKWISE_90, null).apply(tunnel);

			helper.assertTrue(tunnel.sides.contains(Direction.SOUTH), "Sides were not rotated: " + tunnel.sides);
			helper.assertTrue(filtering.getFilter(Direction.SOUTH).is(Items.STONE),
				"Filter did not move from east to south");
			helper.assertTrue(filtering.getFilter(Direction.EAST).isEmpty(), "Old east filter is still there");
			helper.succeed();
		});
	}

	/**
	 * Create #8082 / #8600 / #10482: repacking an order with two recipes, of which only the first can be crafted.
	 * Every item that goes into the Re-Packager must come out again, no more and no less.
	 */
	@GameTest(template = EMPTY)
	public static void repackagerKeepsItemCount(GameTestHelper helper) {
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
