package io.github.blaublue1303.createfixes.gametest;

import java.util.List;
import java.util.UUID;

import com.mojang.authlib.GameProfile;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllItems;
import com.simibubi.create.AllMenuTypes;
import com.simibubi.create.api.contraption.ContraptionMovementSetting;
import com.simibubi.create.content.contraptions.actors.plough.PloughMovementBehaviour;
import com.simibubi.create.content.contraptions.behaviour.MovementContext;
import com.simibubi.create.content.contraptions.glue.SuperGlueEntity;
import com.simibubi.create.content.kinetics.belt.transport.TransportedItemStack;
import com.simibubi.create.content.kinetics.fan.processing.AllFanProcessingTypes;
import com.simibubi.create.content.kinetics.fan.processing.FanProcessing;
import com.simibubi.create.content.kinetics.millstone.MillstoneBlockEntity;
import com.simibubi.create.content.logistics.box.PackageEntity;
import com.simibubi.create.content.logistics.box.PackageItem;
import com.simibubi.create.content.logistics.packagePort.frogport.FrogportBlockEntity;
import com.simibubi.create.content.logistics.packager.InventorySummary;
import com.simibubi.create.content.logistics.packager.PackagerBlock;
import com.simibubi.create.content.logistics.packager.PackagerBlockEntity;
import com.simibubi.create.content.logistics.stockTicker.StockKeeperRequestMenu;
import com.simibubi.create.content.logistics.stockTicker.StockTickerBlockEntity;
import com.simibubi.create.content.redstone.deskBell.DeskBellBlockEntity;
import com.simibubi.create.content.trains.entity.TrainRelocationPacket;
import com.simibubi.create.foundation.recipe.DummyCraftingContainer;

import io.github.blaublue1303.createfixes.CreateFixes;
import io.github.blaublue1303.createfixes.config.CreateVersion;
import net.createmod.catnip.animation.LerpedFloat.Chaser;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * Checks what the fixes of version 0.4.0 do in the world. Each test fails with an unchanged Create.
 * Tests that need classes of newer Create versions are in {@link NewerCreateChecks}.
 *
 * <p>Mit KI-Unterstuetzung (Claude von Anthropic) erstellt.
 */
@GameTestHolder(CreateFixes.MOD_ID)
@PrefixGameTestTemplate(false)
public final class FixBehaviourGameTests {
	private static final String EMPTY = "empty";
	private static final BlockPos CENTER = new BlockPos(1, 1, 1);

	private FixBehaviourGameTests() {}

	static ServerPlayer player(GameTestHelper helper) {
		ServerPlayer player = new ServerPlayer(helper.getLevel().getServer(), helper.getLevel(),
			new GameProfile(UUID.randomUUID(), "createfixes_test"), ClientInformation.createDefault());
		player.setPos(helper.absoluteVec(Vec3.atCenterOf(CENTER).add(0, 1, 0)));
		return player;
	}

	/** Number of items of this kind lying around the test area. */
	static int dropped(GameTestHelper helper, ItemStack kind) {
		return helper.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(helper.absolutePos(CENTER)).inflate(3)).stream()
			.map(ItemEntity::getItem)
			.filter(s -> ItemStack.isSameItemSameComponents(s, kind))
			.mapToInt(ItemStack::getCount)
			.sum();
	}

	/** Create #10426: asking a Packager for 0 items must not take its package. */
	@GameTest(template = EMPTY)
	public static void packagerIgnoresZeroRequest(GameTestHelper helper) {
		helper.setBlock(CENTER, AllBlocks.PACKAGER.getDefaultState());
		PackagerBlockEntity packager = (PackagerBlockEntity) helper.getBlockEntity(CENTER);
		packager.heldBox = PackageItem.containing(List.of(new ItemStack(Items.STONE)));
		helper.assertTrue(packager.inventory.extractItem(0, 0, false).isEmpty(), "0 items requested, but got a package");
		helper.assertTrue(!packager.heldBox.isEmpty(), "The package is gone");
		helper.succeed();
	}

	/** Create #9987 / #10486: the remembered stock keeps its numbers, and an empty inventory is reported as empty. */
	@GameTest(template = EMPTY, timeoutTicks = 140)
	public static void packagerRemembersStock(GameTestHelper helper) {
		helper.setBlock(CENTER.north(), Blocks.CHEST);
		helper.setBlock(CENTER, AllBlocks.PACKAGER.getDefaultState().setValue(PackagerBlock.FACING, Direction.SOUTH));
		ChestBlockEntity chest = (ChestBlockEntity) helper.getBlockEntity(CENTER.north());
		ItemStack iron = new ItemStack(Items.IRON_INGOT);
		chest.setItem(0, iron.copyWithCount(64));
		helper.runAfterDelay(5, () -> {
			PackagerBlockEntity packager = (PackagerBlockEntity) helper.getBlockEntity(CENTER);
			InventorySummary before = packager.getAvailableItems();
			helper.assertTrue(before.getCountOf(iron) == 64, "Packager should see 64 iron, sees " + before.getCountOf(iron));
			chest.getItem(0).shrink(64);
			helper.assertTrue(before.getCountOf(iron) == 64,
				"The remembered stock changed together with the chest, now " + before.getCountOf(iron));
			helper.setBlock(CENTER.north(), Blocks.AIR);
		});
		helper.runAfterDelay(20, () -> ((PackagerBlockEntity) helper.getBlockEntity(CENTER)).getAvailableItems());
		helper.runAfterDelay(100, () -> {
			int left = ((PackagerBlockEntity) helper.getBlockEntity(CENTER)).getAvailableItems().getCountOf(iron);
			helper.assertTrue(left == 0, "The chest is gone, but the Packager still reports " + left + " iron");
			helper.succeed();
		});
	}

	/** Create PR #10541: a Millstone with a full output waits and does not destroy its results. */
	@GameTest(template = EMPTY, timeoutTicks = 600)
	public static void millstoneWaitsWhenFull(GameTestHelper helper) {
		helper.setBlock(CENTER.below(), AllBlocks.CREATIVE_MOTOR.getDefaultState()
			.setValue(BlockStateProperties.FACING, Direction.UP));
		helper.setBlock(CENTER, AllBlocks.MILLSTONE.getDefaultState());
		MillstoneBlockEntity millstone = (MillstoneBlockEntity) helper.getBlockEntity(CENTER);
		millstone.inputInv.setStackInSlot(0, new ItemStack(Items.WHEAT, 8));
		for (int slot = 0; slot < millstone.outputInv.getSlots(); slot++)
			millstone.outputInv.setStackInSlot(slot, new ItemStack(Items.STONE, 64));
		// Enough time for at least one craft: wheat takes 150 ticks at this speed.
		helper.runAfterDelay(250, () -> {
			helper.assertTrue(millstone.getSpeed() != 0, "The Millstone does not turn");
			helper.assertTrue(millstone.inputInv.getStackInSlot(0).getCount() == 8, "Wheat was ground although the output is full");
			for (int slot = 0; slot < millstone.outputInv.getSlots(); slot++)
				millstone.outputInv.setStackInSlot(slot, ItemStack.EMPTY);
			helper.succeedWhen(() -> helper.assertTrue(millstone.inputInv.getStackInSlot(0).getCount() < 8,
				"The Millstone does not continue after it was emptied"));
		});
	}

	/** Create #9288: the package on the tongue of a broken Frogport is dropped once. */
	@GameTest(template = EMPTY)
	public static void frogportDropsPackageInMotion(GameTestHelper helper) {
		helper.setBlock(CENTER, AllBlocks.PACKAGE_FROGPORT.getDefaultState());
		FrogportBlockEntity frogport = (FrogportBlockEntity) helper.getBlockEntity(CENTER);
		ItemStack box = PackageItem.containing(List.of(new ItemStack(Items.STONE, 3)));
		frogport.animatedPackage = box.copy();
		frogport.currentlyDepositing = false;
		frogport.animationProgress.startWithValue(0).chase(1, 0.1, Chaser.LINEAR);
		helper.getLevel().destroyBlock(helper.absolutePos(CENTER), false);
		// A dropped package turns from an item into Create's own entity one tick later.
		helper.runAfterDelay(3, () -> {
			var boxes = helper.getLevel().getEntitiesOfClass(PackageEntity.class, new AABB(helper.absolutePos(CENTER)).inflate(3));
			helper.assertTrue(boxes.size() == 1, "Expected 1 package on the ground, found " + boxes.size());
			helper.assertTrue(ItemStack.isSameItemSameComponents(boxes.get(0).getBox(), box), "The package has other contents");
			helper.succeed();
		});
	}

	/** Create #8007 / #7681: an empty Weighted Ejector accepts more than one item at once. */
	@GameTest(template = EMPTY, timeoutTicks = 300)
	public static void ejectorTakesStacks(GameTestHelper helper) {
		// It only accepts items after it was wound up, so it needs a motor.
		helper.setBlock(CENTER.west(), AllBlocks.CREATIVE_MOTOR.getDefaultState()
			.setValue(BlockStateProperties.FACING, Direction.EAST));
		helper.setBlock(CENTER, AllBlocks.WEIGHTED_EJECTOR.getDefaultState()
			.setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.NORTH));
		helper.succeedWhen(() -> {
			IItemHandler items = helper.getLevel().getCapability(Capabilities.ItemHandler.BLOCK, helper.absolutePos(CENTER), null);
			helper.assertTrue(items != null, "Ejector has no inventory");
			ItemStack rest = items.insertItem(0, new ItemStack(Items.STONE, 32), true);
			helper.assertTrue(rest.isEmpty(), rest.getCount() + " of 32 items were refused");
			helper.assertTrue(items.getSlotLimit(0) > 0, "Slot limit is 0");
		});
	}

	/** Create #7724: the used buckets are part of the grid that gives empty buckets back. */
	@GameTest(template = EMPTY)
	public static void basinKnowsUsedItems(GameTestHelper helper) {
		ItemStackHandler items = new ItemStackHandler(2);
		items.setStackInSlot(0, new ItemStack(Items.STONE));
		items.setStackInSlot(1, new ItemStack(Items.LAVA_BUCKET));
		CraftingInput grid = new DummyCraftingContainer(items, new int[] {1, 1}).asCraftInput();
		helper.assertTrue(grid.items().stream().anyMatch(s -> s.is(Items.LAVA_BUCKET)), "The bucket is missing: " + grid.items());
		new DummyCraftingContainer(items, new int[] {0, 0}).asCraftInput(); // nothing used: must not fail
		helper.succeed();
	}

	/** Create #10151: a ringing Desk Bell remembers its timer. */
	@GameTest(template = EMPTY)
	public static void deskBellSavesTimer(GameTestHelper helper) {
		helper.setBlock(CENTER, AllBlocks.DESK_BELL.getDefaultState());
		DeskBellBlockEntity bell = (DeskBellBlockEntity) helper.getBlockEntity(CENTER);
		bell.ding();
		int timer = bell.saveWithoutMetadata(helper.getLevel().registryAccess()).getInt("Timer");
		helper.assertTrue(timer > 0, "Timer was not saved");
		helper.succeed();
	}

	/** Trial Spawners follow the same setting as normal spawners. */
	@GameTest(template = EMPTY)
	public static void trialSpawnerFollowsSetting(GameTestHelper helper) {
		helper.assertTrue(ContraptionMovementSetting.get(Blocks.SPAWNER) != null, "No setting for spawners");
		helper.assertTrue(ContraptionMovementSetting.get(Blocks.TRIAL_SPAWNER) == ContraptionMovementSetting.get(Blocks.SPAWNER),
			"Trial Spawner has another setting than the Spawner");
		helper.succeed();
	}

	@GameTest(template = EMPTY)
	public static void cardboardSwordIsUnbreakable(GameTestHelper helper) {
		helper.assertTrue(AllItems.CARDBOARD_SWORD.asStack().has(DataComponents.UNBREAKABLE), "Cardboard Sword can break");
		helper.succeed();
	}

	/** Create #10587: a turning drill leaves experience orbs alone. */
	@GameTest(template = EMPTY, timeoutTicks = 100)
	public static void drillSparesExperience(GameTestHelper helper) {
		helper.setBlock(CENTER.below(), AllBlocks.CREATIVE_MOTOR.getDefaultState()
			.setValue(BlockStateProperties.FACING, Direction.UP));
		helper.setBlock(CENTER, AllBlocks.MECHANICAL_DRILL.getDefaultState()
			.setValue(BlockStateProperties.FACING, Direction.UP));
		helper.runAfterDelay(20, () -> {
			BlockPos pos = helper.absolutePos(CENTER);
			Vec3 middle = Vec3.atCenterOf(pos);
			ExperienceOrb orb = new ExperienceOrb(helper.getLevel(), middle.x, middle.y, middle.z, 5);
			BlockState drill = helper.getBlockState(CENTER);
			for (int i = 0; i < 20; i++)
				drill.entityInside(helper.getLevel(), pos, orb);
			helper.assertTrue(orb.isAlive(), "The drill destroyed the orb");
			helper.succeed();
		});
	}

	/** Create #10761: a haunting fan does not reset the washing progress of gravel. */
	@GameTest(template = EMPTY)
	public static void fanKeepsOtherProgress(GameTestHelper helper) {
		TransportedItemStack gravel = new TransportedItemStack(new ItemStack(Items.GRAVEL));
		gravel.processedBy = AllFanProcessingTypes.SPLASHING;
		gravel.processingTime = 10;
		FanProcessing.applyProcessing(gravel, helper.getLevel(), AllFanProcessingTypes.HAUNTING);
		helper.assertTrue(gravel.processedBy == AllFanProcessingTypes.SPLASHING && gravel.processingTime == 10,
			"Washing progress was reset, time is " + gravel.processingTime);
		FanProcessing.applyProcessing(gravel, helper.getLevel(), AllFanProcessingTypes.SPLASHING);
		helper.assertTrue(gravel.processingTime == 9, "Washing does not go on, time is " + gravel.processingTime);
		helper.succeed();
	}

	/** Create #10669: the hoe of a Mechanical Plough does not wear out. */
	@GameTest(template = EMPTY)
	public static void ploughHoeIsUnbreakable(GameTestHelper helper) throws ReflectiveOperationException {
		MovementContext context = new MovementContext(helper.getLevel(), new StructureTemplate.StructureBlockInfo(BlockPos.ZERO,
			AllBlocks.MECHANICAL_PLOUGH.getDefaultState(), null), null);
		var getPlayer = PloughMovementBehaviour.class.getDeclaredMethod("getPlayer", MovementContext.class);
		getPlayer.setAccessible(true);
		Player player = (Player) getPlayer.invoke(new PloughMovementBehaviour(), context);
		helper.assertTrue(player.getMainHandItem().has(DataComponents.UNBREAKABLE), "Plough uses " + player.getMainHandItem());
		helper.succeed();
	}

	/** Create #10834: explosions skip glue. */
	@GameTest(template = EMPTY)
	public static void explosionsSkipGlue(GameTestHelper helper) {
		SuperGlueEntity glue = new SuperGlueEntity(helper.getLevel(), new AABB(helper.absolutePos(CENTER)));
		helper.assertTrue(glue.ignoreExplosion(null), "Glue takes part in explosions");
		helper.succeed();
	}

	/** Create #10471: the server opens the menu that the client shows. */
	@GameTest(template = EMPTY)
	public static void stockKeeperOpensRequestMenu(GameTestHelper helper) {
		helper.setBlock(CENTER, AllBlocks.STOCK_TICKER.getDefaultState());
		var menu = StockKeeperRequestMenu.create(1, player(helper).getInventory(),
			(StockTickerBlockEntity) helper.getBlockEntity(CENTER));
		helper.assertTrue(menu.getType() == AllMenuTypes.STOCK_KEEPER_REQUEST.get(), "Wrong menu type");
		helper.succeed();
	}

	/** Create #10721: moving a train that is gone is ignored instead of throwing an error. */
	@GameTest(template = EMPTY)
	public static void missingTrainIsIgnored(GameTestHelper helper) {
		new TrainRelocationPacket(UUID.randomUUID(), helper.absolutePos(CENTER), Vec3.ZERO, -1, false, null).handle(player(helper));
		helper.succeed();
	}

	/** The remembered address patterns give the same answers as before, also when asked again. */
	@GameTest(template = EMPTY)
	public static void addressesStillMatch(GameTestHelper helper) {
		for (int i = 0; i < 2; i++) {
			helper.assertTrue(PackageItem.matchAddress("Base 1", "Base *"), "'Base 1' should match 'Base *'");
			helper.assertTrue(PackageItem.matchAddress("Base *", "Base 1"), "'Base *' should match 'Base 1'");
			helper.assertTrue(!PackageItem.matchAddress("Farm", "Base *"), "'Farm' should not match 'Base *'");
			helper.assertTrue(PackageItem.matchAddress("a.b", "a.b") && !PackageItem.matchAddress("axb", "a.b"), "A dot is a normal character");
		}
		helper.succeed();
	}

	/** Create #10026: a Smart Observer recognises a Shulker Box by its content. */
	@GameTest(template = EMPTY)
	public static void smartObserverSeesShulkerContent(GameTestHelper helper) {
		SmartObserverCheck.run(helper, CENTER);
	}

	// Below: only for Create versions that have the classes and the bug.

	@GameTest(template = EMPTY)
	public static void emptyFiltersFollowTheirSettings(GameTestHelper helper) {
		if (CreateVersion.isBetween("6.0.7", null))
			NewerCreateChecks.emptyFilters(helper);
		helper.succeed();
	}

	@GameTest(template = EMPTY)
	public static void equalToolboxesAreEqual(GameTestHelper helper) {
		if (CreateVersion.isBetween("6.0.6", null))
			NewerCreateChecks.toolboxes(helper);
		helper.succeed();
	}

	@GameTest(template = EMPTY)
	public static void treeFertilizerKeepsNoSapling(GameTestHelper helper) {
		if (CreateVersion.isBetween("6.0.9", null))
			NewerCreateChecks.treeFertilizer(helper);
		helper.succeed();
	}

	@GameTest(template = EMPTY)
	public static void collisionWithoutDistance(GameTestHelper helper) throws ReflectiveOperationException {
		if (CreateVersion.isBetween("6.0.10", "6.0.11"))
			NewerCreateChecks.collision(helper);
		helper.succeed();
	}

	@GameTest(template = EMPTY)
	public static void unpackingDropsTheRest(GameTestHelper helper) {
		if (CreateVersion.isBetween("6.0.3", null))
			UnpackingCheck.run(helper, CENTER);
		helper.succeed();
	}
}
