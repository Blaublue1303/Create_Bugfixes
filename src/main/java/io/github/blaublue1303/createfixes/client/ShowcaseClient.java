package io.github.blaublue1303.createfixes.client;

import java.util.UUID;

import com.simibubi.create.AllBlocks;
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
                    if (ticks == 40) {
                        IntegratedServer server = mc.getSingleplayerServer();
                        server.execute(() -> configureSwitch(server.overworld()));
                    }
                    if (ticks == 80) {
                        IntegratedServer server = mc.getSingleplayerServer();
                        server.execute(() -> reportSwitch(server.overworld()));
                    }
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
                        moveMouse(mc, 0, 0);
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
     * Three blocks north of the player: a chest with 9 swords and 9 x 16 ender pearls, watched by a Threshold Switch in
     * "Stacks" mode with a lamp next to it (#7688, #9489, #9490). The switch is configured later, once its behaviours
     * have found the chest.
     */
    private static void buildScene(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        level.setDayTime(6000);
        level.getGameRules().getRule(GameRules.RULE_DAYLIGHT).set(false, level.getServer());
        level.getGameRules().getRule(GameRules.RULE_WEATHER_CYCLE).set(false, level.getServer());
        BlockPos o = player.blockPosition();
        origin = o;

        BlockPos chest = o.offset(0, 0, -3);
        level.setBlock(chest, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.SOUTH), 3);
        switchPos = chest.south();
        level.setBlock(switchPos, AllBlocks.THRESHOLD_SWITCH.getDefaultState()
                .setValue(HorizontalDirectionalBlock.FACING, Direction.NORTH)
                .setValue(com.simibubi.create.content.redstone.DirectedDirectionalBlock.TARGET, AttachFace.WALL), 3);
        level.setBlock(switchPos.east(), Blocks.REDSTONE_LAMP.defaultBlockState(), 3);
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -4; dz <= -1; dz++) {
                level.setBlock(o.offset(dx, -1, dz), Blocks.POLISHED_ANDESITE.defaultBlockState(), 3);
            }
        }
        CreateFixes.LOGGER.info("[showcase] switch block: {}", level.getBlockState(switchPos));
        player.teleportTo(level, o.getX() + 2.6, o.getY(), o.getZ() + 0.4, 145, 28);
    }

    /** Switches to "Stacks" mode first, then fills the chest, so the switch re-counts the inventory in that mode. */
    private static void configureSwitch(ServerLevel level) {
        if (level.getBlockEntity(switchPos) instanceof ThresholdSwitchBlockEntity be) {
            be.inStacks = true;
            be.onWhenAbove = 16 * 64;
            be.offWhenBelow = 8 * 64;
            be.sendData();
            CreateFixes.LOGGER.info("[showcase] switch set to stacks mode");
        } else {
            CreateFixes.LOGGER.error("[showcase] configure: no switch at {}", switchPos);
        }
        if (level.getBlockEntity(switchPos.north()) instanceof ChestBlockEntity box) {
            for (int i = 0; i < 9; i++) {
                box.setItem(i, new ItemStack(Items.DIAMOND_SWORD));
                box.setItem(9 + i, new ItemStack(Items.ENDER_PEARL, 16));
            }
            box.setChanged();
        }
    }

    private static void reportSwitch(ServerLevel level) {
        if (level.getBlockEntity(switchPos) instanceof ThresholdSwitchBlockEntity be) {
            for (Class<?> c = be.getClass(); c != null; c = c.getSuperclass()) {
                for (java.lang.reflect.Field f : c.getDeclaredFields()) {
                    String n = f.getName().toLowerCase();
                    if (n.contains("stack") || n.contains("createfixes") || n.contains("level")) {
                        try {
                            f.setAccessible(true);
                            CreateFixes.LOGGER.info("[showcase] field {}.{} = {}", c.getSimpleName(), f.getName(), f.get(be));
                        } catch (ReflectiveOperationException | RuntimeException e) {
                            CreateFixes.LOGGER.info("[showcase] field {}.{} (unreadable)", c.getSimpleName(), f.getName());
                        }
                    }
                }
            }
            be.updateCurrentLevel();
            be.sendData();
            CreateFixes.LOGGER.info("[showcase] switch: level {} of {}, inStacks {}, state {}", be.currentLevel, be.currentMaxLevel, be.inStacks,
                    level.getBlockState(switchPos));
        } else {
            CreateFixes.LOGGER.error("[showcase] no threshold switch at {}: {}", switchPos, level.getBlockState(switchPos));
        }
    }

    private static void screenshot(Minecraft mc, String name) {
        Screenshot.grab(mc.gameDirectory, name, mc.getMainRenderTarget(), message -> {});
        CreateFixes.LOGGER.info("[showcase] screenshot {}", name);
    }

    /** Moves Minecraft's mouse through its cursor callback (as in the Big Create Auto Crafter smoke test), so no tooltip covers the GUI. */
    private static void moveMouse(Minecraft mc, double x, double y) {
        long window = mc.getWindow().getWindow();
        org.lwjgl.glfw.GLFWCursorPosCallback callback = org.lwjgl.glfw.GLFW.glfwSetCursorPosCallback(window, null);
        org.lwjgl.glfw.GLFW.glfwSetCursorPosCallback(window, callback);
        if (callback != null) {
            callback.invoke(window, x, y);
        }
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
