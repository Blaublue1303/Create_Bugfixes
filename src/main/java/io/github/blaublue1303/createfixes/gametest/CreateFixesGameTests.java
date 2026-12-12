package io.github.blaublue1303.createfixes.gametest;

import java.util.List;
import java.util.UUID;

import com.mojang.authlib.GameProfile;

import com.simibubi.create.AllBlockEntityTypes;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.api.contraption.transformable.MovedBlockTransformerRegistries;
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
}
