package io.github.blaublue1303.createfixes.client;

import java.util.UUID;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.decoration.copycat.CopycatBlockEntity;
import com.simibubi.create.content.redstone.thresholdSwitch.ThresholdSwitchBlockEntity;
import com.simibubi.create.content.redstone.thresholdSwitch.ThresholdSwitchScreen;

import io.github.blaublue1303.createfixes.CreateFixes;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.AccessibilityOnboardingScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.client.tutorial.TutorialSteps;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.RailShape;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;

/**
 * Takes pictures for the CurseForge page (dev only, run config {@code clientShowcase}, system property
 * {@value #PROPERTY}). Creates a flat world, builds a small scene with fixed Create blocks, takes screenshots into
 * {@code screenshots/} of the game directory and closes the game.
 *
 * <p>Made with AI assistance (Claude by Anthropic).
 */
public final class ShowcaseClient {
    public static final String PROPERTY = "createfixes.showcase";

    private enum Phase { WAIT_TITLE, LOADING_WORLD, WORLD, SWITCH_SCREEN, DONE }

    private static Phase phase = Phase.WAIT_TITLE;
    private static int ticks;
    private static volatile BlockPos origin;
    private static volatile BlockPos switchPos;

    private ShowcaseClient() {
    }

    public static boolean enabled() {
        return Boolean.getBoolean(PROPERTY);
    }

    public static void register() {
        NeoForge.EVENT_BUS.addListener(ShowcaseClient::onClientTick);
    }

    private static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        ticks++;
        try {
            switch (phase) {
                case WAIT_TITLE -> {
                    boolean menu = mc.screen instanceof TitleScreen || mc.screen instanceof AccessibilityOnboardingScreen;
                    if (menu && mc.getOverlay() == null && ticks > 20) {
                        mc.options.pauseOnLostFocus = false;
                        mc.options.guiScale().set(3);
                        mc.resizeDisplay();
                        createWorld(mc);
                        next(Phase.LOADING_WORLD);
                    }
                }
                case LOADING_WORLD -> {
                    if (mc.player != null && mc.screen == null && mc.getSingleplayerServer() != null && mc.player.onGround() && ticks > 40) {
                        IntegratedServer server = mc.getSingleplayerServer();
                        UUID id = mc.player.getUUID();
                        server.execute(() -> buildScene(server.getPlayerList().getPlayer(id)));
                        next(Phase.WORLD);
                    }
                }
                case WORLD -> {
                    if (ticks == 100) {
                        mc.options.hideGui = true;
                    }
                    if (ticks == 105) {
                        screenshot(mc, "createfixes-scene.png");
                        mc.options.hideGui = false;
                    }
                    if (ticks == 110 && mc.level.getBlockEntity(switchPos) instanceof ThresholdSwitchBlockEntity be) {
                        mc.setScreen(new ThresholdSwitchScreen(be));
                        next(Phase.SWITCH_SCREEN);
                    }
                    if (ticks > 200) {
                        CreateFixes.LOGGER.error("[showcase] threshold switch not found on the client");
                        finish(mc);
                    }
                }
                case SWITCH_SCREEN -> {
                    if (ticks == 20) {
                        screenshot(mc, "createfixes-threshold-switch.png");
                        finish(mc);
                    }
                }
                case DONE -> {
                }
            }
        } catch (RuntimeException e) {
            CreateFixes.LOGGER.error("[showcase] failed in phase {}", phase, e);
            finish(mc);
        }
    }

    private static void createWorld(Minecraft mc) {
        mc.getTutorial().setStep(TutorialSteps.NONE);
        String name = "createfixes-showcase-" + System.currentTimeMillis();
        LevelSettings settings = new LevelSettings(name, GameType.CREATIVE, false, Difficulty.PEACEFUL, true, new GameRules(),
                WorldDataConfiguration.DEFAULT);
        mc.createWorldOpenFlows().createFreshLevel(name, settings, new WorldOptions(0L, false, false),
                access -> access.registryOrThrow(Registries.WORLD_PRESET).getHolderOrThrow(WorldPresets.FLAT).value().createWorldDimensions(),
                mc.screen);
    }

    /**
     * Four blocks north of the player: a chest with swords and ender pearls watched by a Threshold Switch in "Stacks"
     * mode (#7688, #9489, #9490) with a lamp, Copycat Steps and Panels (#10890) and a track with a Controller Rail
     * (#10674).
     */
    private static void buildScene(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        level.setDayTime(6000);
        level.getGameRules().getRule(GameRules.RULE_DAYLIGHT).set(false, level.getServer());
        level.getGameRules().getRule(GameRules.RULE_WEATHER_CYCLE).set(false, level.getServer());
        BlockPos o = player.blockPosition();
        origin = o;

        // Chest with 9 swords and 9 x 16 ender pearls: 18 of 27 stacks with the fix.
        BlockPos chest = o.offset(-3, 0, -5);
        level.setBlock(chest, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.SOUTH), 3);
        if (level.getBlockEntity(chest) instanceof ChestBlockEntity box) {
            for (int i = 0; i < 9; i++) {
                box.setItem(i, new ItemStack(Items.DIAMOND_SWORD));
                box.setItem(9 + i, new ItemStack(Items.ENDER_PEARL, 16));
            }
            box.setChanged();
        }
        switchPos = chest.south();
        level.setBlock(switchPos, AllBlocks.THRESHOLD_SWITCH.getDefaultState()
                .setValue(HorizontalDirectionalBlock.FACING, Direction.NORTH)
                .setValue(com.simibubi.create.content.redstone.DirectedDirectionalBlock.TARGET, AttachFace.WALL), 3);
        level.setBlock(switchPos.east(), Blocks.REDSTONE_LAMP.defaultBlockState(), 3);
        level.setBlock(chest.below(), Blocks.POLISHED_ANDESITE.defaultBlockState(), 3);
        if (level.getBlockEntity(switchPos) instanceof ThresholdSwitchBlockEntity be) {
            be.inStacks = true;
            be.onWhenAbove = 16;
            be.offWhenBelow = 8;
            be.updateCurrentLevel();
            be.sendData();
        }

        // Copycat Steps and Panels made of oak planks and andesite.
        BlockState step = AllBlocks.COPYCAT_STEP.getDefaultState();
        BlockState panel = AllBlocks.COPYCAT_PANEL.getDefaultState().setValue(BlockStateProperties.FACING, Direction.SOUTH);
        for (int dx = 0; dx < 3; dx++) {
            placeCopycat(level, o.offset(dx, 0, -5), step, Blocks.OAK_PLANKS.defaultBlockState());
            placeCopycat(level, o.offset(dx, 1, -5), panel, Blocks.POLISHED_ANDESITE.defaultBlockState());
        }

        // A short track with a Controller Rail in the middle.
        for (int dx = 4; dx <= 8; dx++) {
            BlockPos rail = o.offset(dx, 0, -5);
            BlockState state = dx == 6
                    ? AllBlocks.CONTROLLER_RAIL.getDefaultState().setValue(BlockStateProperties.RAIL_SHAPE_STRAIGHT, RailShape.EAST_WEST)
                    : Blocks.RAIL.defaultBlockState().setValue(BlockStateProperties.RAIL_SHAPE, RailShape.EAST_WEST);
            level.setBlock(rail, state, 3);
        }
        level.setBlock(o.offset(6, 0, -6), Blocks.REDSTONE_TORCH.defaultBlockState(), 3);

        player.teleportTo(level, o.getX() + 2.5, o.getY() + 1.5, o.getZ() + 1.5, 180, 22);
    }

    private static void placeCopycat(ServerLevel level, BlockPos pos, BlockState copycat, BlockState material) {
        level.setBlock(pos, copycat, 3);
        if (level.getBlockEntity(pos) instanceof CopycatBlockEntity be) {
            be.setMaterial(material);
            be.setConsumedItem(new ItemStack(material.getBlock()));
        }
    }

    private static void screenshot(Minecraft mc, String name) {
        Screenshot.grab(mc.gameDirectory, name, mc.getMainRenderTarget(), message -> {});
        CreateFixes.LOGGER.info("[showcase] screenshot {}", name);
    }

    private static void next(Phase newPhase) {
        phase = newPhase;
        ticks = 0;
    }

    private static void finish(Minecraft mc) {
        phase = Phase.DONE;
        CreateFixes.LOGGER.info("[showcase] done");
        mc.stop();
    }
}
