package io.github.blaublue1303.createfixes.gametest;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.mojang.authlib.GameProfile;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.contraptions.wrench.RadialWrenchMenuSubmitPacket;
import com.simibubi.create.content.kinetics.chainConveyor.ChainConveyorBlockEntity;
import com.simibubi.create.content.kinetics.chainConveyor.ChainConveyorConnectionPacket;
import com.simibubi.create.content.kinetics.deployer.DeployerHandler;
import com.simibubi.create.content.kinetics.fan.AirCurrent;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlock;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlock.PanelSlot;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlockEntity;
import com.simibubi.create.content.logistics.packager.InventorySummary;
import com.simibubi.create.content.logistics.packager.PackagerBlockEntity;
import com.simibubi.create.content.logistics.packagerLink.LogisticallyLinkedBlockItem;
import com.simibubi.create.content.trains.station.GlobalStation;
import com.simibubi.create.foundation.utility.BlockHelper;

import io.github.blaublue1303.createfixes.CreateFixes;
import io.github.blaublue1303.createfixes.config.CreateVersion;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.TntBlock;
import net.minecraft.world.level.block.TurtleEggBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * Checks what the fixes of version 0.5.0 do in the world. Each test fails with an unchanged Create.
 *
 * <p>Mit KI-Unterstuetzung (Claude von Anthropic) erstellt.
 */
@GameTestHolder(CreateFixes.MOD_ID)
@PrefixGameTestTemplate(false)
public final class MoreFixGameTests {
	private static final String EMPTY = "empty";
	private static final BlockPos CENTER = new BlockPos(1, 1, 1);

	private MoreFixGameTests() {}

	/** A survival player with a connection that ignores everything, next to the test area's centre. */
	private static FakePlayer survivalPlayer(GameTestHelper helper) {
		FakePlayer player = new FakePlayer(helper.getLevel(), new GameProfile(UUID.randomUUID(), "createfixes_fake"));
		player.gameMode.changeGameModeForPlayer(GameType.SURVIVAL);
		player.setPos(helper.absoluteVec(Vec3.atCenterOf(CENTER).add(0, 1, 0)));
		return player;
	}

	/** Create #9302 / #9765: chains come back once, no matter how often the click arrives. */
	@GameTest(template = EMPTY)
	public static void chainsComeBackOnce(GameTestHelper helper) {
		BlockPos first = new BlockPos(0, 1, 0);
		BlockPos second = new BlockPos(2, 1, 2);
		helper.setBlock(first, AllBlocks.CHAIN_CONVEYOR.getDefaultState());
		helper.setBlock(second, AllBlocks.CHAIN_CONVEYOR.getDefaultState());
		helper.runAfterDelay(5, () -> {
			BlockPos from = helper.absolutePos(first);
			BlockPos to = helper.absolutePos(second);
			((ChainConveyorBlockEntity) helper.getBlockEntity(first)).addConnectionTo(to);
			((ChainConveyorBlockEntity) helper.getBlockEntity(second)).addConnectionTo(from);
			FakePlayer player = survivalPlayer(helper);
			for (int click = 0; click < 10; click++)
				new ChainConveyorConnectionPacket(from, to, new ItemStack(Items.CHAIN), false).handle(player);
			int chains = player.getInventory().countItem(Items.CHAIN);
			int cost = ChainConveyorBlockEntity.getChainCost(to.subtract(from));
			helper.assertTrue(chains == cost, "Expected " + cost + " chains, got " + chains);
			helper.succeed();
		});
	}

	/** Create #9799: a station forgets a Postbox that was moved away, and keeps the one that is still there. */
	@GameTest(template = EMPTY)
	@SuppressWarnings({"unchecked", "rawtypes"})
	public static void stationForgetsMovedPostbox(GameTestHelper helper) {
		helper.setBlock(CENTER, AllBlocks.PACKAGE_POSTBOXES.get(DyeColor.WHITE).getDefaultState());
		GlobalStation station = new GlobalStation();
		station.blockEntityDimension = helper.getLevel().dimension();
		BlockPos present = helper.absolutePos(CENTER);
		BlockPos moved = present.above();
		// The value type is another class in older Create versions, and the station does not look at it without a train.
		Map ports = station.connectedPorts;
		ports.put(present, null);
		ports.put(moved, null);
		station.runMailTransfer();
		helper.assertTrue(ports.containsKey(present), "The station forgot a Postbox that is still there");
		helper.assertTrue(!ports.containsKey(moved), "The station still knows the moved Postbox");
		helper.succeed();
	}

	/** Create #10247: a Toolbox drops from an explosion of any size. */
	@GameTest(template = EMPTY)
	public static void toolboxSurvivesExplosion(GameTestHelper helper) {
		BlockState toolbox = AllBlocks.TOOLBOXES.get(DyeColor.RED).getDefaultState();
		helper.setBlock(CENTER, toolbox);
		// The chance to drop is one divided by this radius.
		List<ItemStack> drops = toolbox.getDrops(new LootParams.Builder(helper.getLevel())
			.withParameter(LootContextParams.ORIGIN, helper.absoluteVec(Vec3.atCenterOf(CENTER)))
			.withParameter(LootContextParams.TOOL, ItemStack.EMPTY)
			.withParameter(LootContextParams.EXPLOSION_RADIUS, 1_000_000f)
			.withOptionalParameter(LootContextParams.BLOCK_ENTITY, helper.getBlockEntity(CENTER)));
		helper.assertTrue(drops.size() == 1 && drops.get(0).is(toolbox.getBlock().asItem()), "Drops are " + drops);
		helper.succeed();
	}

	/** Create #10408 / #8135: a stock that cannot be written does not stop the Packager from being saved. */
	@GameTest(template = EMPTY)
	public static void packagerSavesWithBrokenStock(GameTestHelper helper) throws ReflectiveOperationException {
		helper.setBlock(CENTER, AllBlocks.PACKAGER.getDefaultState());
		PackagerBlockEntity packager = (PackagerBlockEntity) helper.getBlockEntity(CENTER);
		InventorySummary broken = new InventorySummary();
		broken.add(new ItemStack(Items.STONE), -5);
		var stock = PackagerBlockEntity.class.getDeclaredField("availableItems");
		stock.setAccessible(true);
		stock.set(packager, broken);
		CompoundTag saved = packager.saveWithoutMetadata(helper.getLevel().registryAccess());
		helper.assertTrue(saved.contains("HeldBox"), "The Packager was not saved completely");
		packager.loadWithComponents(saved, helper.getLevel().registryAccess());
		helper.succeed();
	}

	/** Create #10054: two slots with the same item are taken from two Packagers if one does not have enough. */
	@GameTest(template = EMPTY, timeoutTicks = 100)
	public static void repeatedItemsUseAllPackagers(GameTestHelper helper) {
		if (CreateVersion.isBetween("6.0.3", null))
			RepeatedItemsCheck.run(helper);
		else
			helper.succeed();
	}

	/** Create #10922: a click on the side of a Factory Gauge fills the slot on that side, for all sides. */
	@GameTest(template = EMPTY)
	public static void gaugesAttachOnEverySide(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		BlockPos pos = helper.absolutePos(CENTER);
		Vec3 corner = Vec3.atLowerCornerOf(pos);
		BlockState state = AllBlocks.FACTORY_GAUGE.getDefaultState()
			.setValue(BlockStateProperties.ATTACH_FACE, AttachFace.FLOOR);
		FakePlayer player = survivalPlayer(helper);
		for (Direction side : Direction.Plane.HORIZONTAL) {
			Vec3 out = Vec3.atLowerCornerOf(side.getNormal());
			// The gauge lies on the opposite half, so that there is room on the clicked side.
			Vec3 middle = corner.add(0.5, 1 / 16d, 0.5).subtract(out.scale(0.25)).add(out.yRot((float) Math.PI / 2).scale(0.25));
			helper.setBlock(CENTER, Blocks.AIR);
			helper.setBlock(CENTER, state);
			FactoryPanelBlockEntity gauges = (FactoryPanelBlockEntity) helper.getBlockEntity(CENTER);
			PanelSlot first = FactoryPanelBlock.getTargetedSlot(pos, state, middle);
			PanelSlot expected = FactoryPanelBlock.getTargetedSlot(pos, state, middle.add(out.scale(0.5)));
			helper.assertTrue(first != expected, "The test uses the same slot twice");
			gauges.addPanel(first, UUID.randomUUID());
			ItemStack gauge = AllBlocks.FACTORY_GAUGE.asStack();
			LogisticallyLinkedBlockItem.assignFrequency(gauge, player, UUID.randomUUID());
			state.useItemOn(gauge, level, player, InteractionHand.MAIN_HAND,
				new BlockHitResult(middle.add(out.scale(0.25)), side, pos, false));
			helper.assertTrue(gauges.panels.get(expected).isActive(), "No gauge placed after a click on side " + side);
		}
		helper.succeed();
	}

	/** Create #10292: a Drill lets the air of a fan through or not, but does the same in all directions. */
	@GameTest(template = EMPTY)
	public static void fansTreatDirectionsEqually(GameTestHelper helper) {
		for (Direction flow : Direction.values()) {
			for (Direction facing : Direction.values()) {
				if (facing.getAxis() == flow.getAxis())
					continue;
				helper.setBlock(CENTER, AllBlocks.MECHANICAL_DRILL.getDefaultState().setValue(BlockStateProperties.FACING, facing));
				float reach = AirCurrent.getFlowLimit(helper.getLevel(), helper.absolutePos(CENTER.relative(flow.getOpposite())), 1, flow);
				helper.assertTrue(reach == 1, "Air towards " + flow + " is blocked by a Drill facing " + facing + " after " + reach);
			}
		}
		helper.succeed();
	}

	/** Create #9381: a Deployer takes one of four Turtle Eggs. */
	@GameTest(template = EMPTY)
	public static void deployerTakesOneEgg(GameTestHelper helper) {
		helper.setBlock(CENTER.below(), Blocks.STONE);
		helper.setBlock(CENTER, Blocks.TURTLE_EGG.defaultBlockState().setValue(TurtleEggBlock.EGGS, 4));
		FakePlayer player = survivalPlayer(helper);
		DeployerHandler.tryHarvestBlock(player, player.gameMode, helper.absolutePos(CENTER));
		BlockState left = helper.getBlockState(CENTER);
		helper.assertTrue(left.is(Blocks.TURTLE_EGG) && left.getValue(TurtleEggBlock.EGGS) == 3, "Left over: " + left);
		helper.succeed();
	}

	/** Create #10459: ice turns into water without block drops, too. */
	@GameTest(template = EMPTY)
	public static void iceMeltsWithoutDrops(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		helper.setBlock(CENTER.below(), Blocks.STONE);
		helper.setBlock(CENTER, Blocks.ICE);
		GameRules.BooleanValue drops = level.getGameRules().getRule(GameRules.RULE_DOBLOCKDROPS);
		boolean before = drops.get();
		BlockState result;
		// Everything in one go, so that no other test sees the changed rule.
		drops.set(false, level.getServer());
		try {
			BlockHelper.destroyBlock(level, helper.absolutePos(CENTER), 0, stack -> {});
			result = helper.getBlockState(CENTER);
		} finally {
			drops.set(before, level.getServer());
			helper.setBlock(CENTER, Blocks.AIR);
		}
		helper.assertTrue(result.is(Blocks.WATER), "The ice became " + result);
		helper.succeed();
	}

	/** Create #10530: the rotation menu turns blocks in reach, and nothing else. */
	@GameTest(template = EMPTY)
	public static void wrenchMenuOnlyRotates(GameTestHelper helper) {
		FakePlayer player = survivalPlayer(helper);
		BlockPos pos = helper.absolutePos(CENTER);
		helper.setBlock(CENTER, Blocks.TNT);
		new RadialWrenchMenuSubmitPacket(pos, Blocks.TNT.defaultBlockState().setValue(TntBlock.UNSTABLE, true)).handle(player);
		helper.assertTrue(!helper.getBlockState(CENTER).getValue(TntBlock.UNSTABLE), "The menu made TNT unstable");

		BlockState shaft = AllBlocks.SHAFT.getDefaultState().setValue(BlockStateProperties.AXIS, Direction.Axis.Y);
		BlockState turned = shaft.setValue(BlockStateProperties.AXIS, Direction.Axis.X);
		helper.setBlock(CENTER, shaft);
		Vec3 near = player.position();
		player.setPos(near.add(0, 40, 0));
		new RadialWrenchMenuSubmitPacket(pos, turned).handle(player);
		helper.assertTrue(helper.getBlockState(CENTER).getValue(BlockStateProperties.AXIS) == Direction.Axis.Y,
			"The menu turned a block 40 blocks away");
		player.setPos(near);
		new RadialWrenchMenuSubmitPacket(pos, turned).handle(player);
		helper.assertTrue(helper.getBlockState(CENTER).getValue(BlockStateProperties.AXIS) == Direction.Axis.X,
			"The menu does not turn blocks any more");
		helper.succeed();
	}

	/** Create #10289: the Diving Helmet gives air to someone who drowns and touches lava. */
	@GameTest(template = EMPTY)
	public static void helmetGivesAirNextToLava(GameTestHelper helper) {
		if (CreateVersion.isBetween("6.0.7", null))
			DivingHelmetCheck.run(helper);
		helper.succeed();
	}
}
