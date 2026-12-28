package io.github.blaublue1303.createfixes;

import com.mojang.logging.LogUtils;
import io.github.blaublue1303.createfixes.config.CreateVersion;
import io.github.blaublue1303.createfixes.config.FixConfig;
import io.github.blaublue1303.createfixes.config.FixSummary;
import io.github.blaublue1303.createfixes.fix.CardboardSwordDurability;
import io.github.blaublue1303.createfixes.fix.Issue9174BrassTunnelRotation;
import io.github.blaublue1303.createfixes.fix.TrialSpawnerMovement;
import io.github.blaublue1303.createfixes.mixinplugin.CreateFixesMixinPlugin;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.event.lifecycle.FMLLoadCompleteEvent;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent;
import org.slf4j.Logger;

/**
 * Einstiegspunkt von Create Bugfixes.
 *
 * <p>Mit KI-Unterstuetzung (Claude von Anthropic) erstellt.
 *
 * Die eigentlichen Fixes liegen als Mixins in {@code io.github.blaublue1303.createfixes.mixin}
 * (eine Klasse pro Create-Issue), als Registrierungen ueber Creates API in
 * {@code io.github.blaublue1303.createfixes.fix} oder als Daten-Tags unter {@code src/main/resources/data}.
 * Die Liste der geplanten Fixes steht in TODO.md.
 */
@Mod(CreateFixes.MOD_ID)
public final class CreateFixes {
    public static final String MOD_ID = "createfixes";
    public static final Logger LOGGER = LogUtils.getLogger();

    /** Create classes changed by the fix mixins (server and client). */
    public static final List<String> MIXIN_TARGETS = List.of(
            "com.simibubi.create.content.contraptions.actors.plough.PloughMovementBehaviour",
            "com.simibubi.create.content.contraptions.glue.SuperGlueEntity",
            "com.simibubi.create.content.contraptions.piston.PistonContraption",
            "com.simibubi.create.content.contraptions.wrench.RadialWrenchMenuSubmitPacket",
            "com.simibubi.create.content.decoration.copycat.CopycatBlock",
            "com.simibubi.create.content.equipment.TreeFertilizerItem",
            "com.simibubi.create.content.equipment.armor.DivingHelmetItem",
            "com.simibubi.create.content.equipment.potatoCannon.PotatoProjectileEntity",
            "com.simibubi.create.content.equipment.toolbox.ToolboxBlock",
            "com.simibubi.create.content.equipment.toolbox.ToolboxInventory",
            "com.simibubi.create.content.kinetics.belt.transport.BeltFunnelInteractionHandler",
            "com.simibubi.create.content.kinetics.chainConveyor.ChainConveyorConnectionPacket",
            "com.simibubi.create.content.kinetics.deployer.DeployerHandler",
            "com.simibubi.create.content.kinetics.drill.DrillBlock",
            "com.simibubi.create.content.kinetics.fan.AirCurrent",
            "com.simibubi.create.content.kinetics.fan.processing.FanProcessing",
            "com.simibubi.create.content.kinetics.millstone.MillstoneBlockEntity",
            "com.simibubi.create.content.logistics.box.PackageItem",
            "com.simibubi.create.content.logistics.depot.DepotBehaviour",
            "com.simibubi.create.content.logistics.depot.DepotItemHandler",
            "com.simibubi.create.content.logistics.depot.EjectorBlock",
            "com.simibubi.create.content.logistics.depot.EjectorBlockEntity",
            "com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlock",
            "com.simibubi.create.content.logistics.filter.FilterItemStack$AttributeFilterItemStack",
            "com.simibubi.create.content.logistics.filter.FilterItemStack$ListFilterItemStack",
            "com.simibubi.create.content.logistics.packagePort.PackagePortBlockEntity",
            "com.simibubi.create.content.logistics.packagePort.frogport.FrogportBlockEntity",
            "com.simibubi.create.content.logistics.packager.PackagerBlockEntity",
            "com.simibubi.create.content.logistics.packager.PackagerItemHandler",
            "com.simibubi.create.content.logistics.packager.repackager.PackageRepackageHelper",
            "com.simibubi.create.content.logistics.packagerLink.LogisticsManager",
            "com.simibubi.create.content.logistics.stockTicker.StockKeeperRequestMenu",
            "com.simibubi.create.content.redstone.deskBell.DeskBellBlockEntity",
            "com.simibubi.create.content.redstone.smartObserver.SmartObserverBlock",
            "com.simibubi.create.content.redstone.smartObserver.SmartObserverBlockEntity",
            "com.simibubi.create.content.redstone.thresholdSwitch.ThresholdSwitchBlockEntity",
            "com.simibubi.create.content.schematics.cannon.MaterialChecklist",
            "com.simibubi.create.content.trains.entity.TrainRelocationPacket",
            "com.simibubi.create.content.trains.station.GlobalStation",
            "com.simibubi.create.foundation.collision.ContinuousOBBCollider$ContinuousSeparationManifold",
            "com.simibubi.create.foundation.fluid.FluidHelper",
            "com.simibubi.create.foundation.recipe.DummyCraftingContainer",
            "com.simibubi.create.foundation.utility.BlockHelper",
            "com.simibubi.create.impl.unpacking.DefaultUnpackingHandler");

    /** Create classes changed by the client-only fix mixins. */
    private static final List<String> CLIENT_MIXIN_TARGETS = List.of(
            "com.simibubi.create.AllKeys",
            "com.simibubi.create.content.equipment.armor.BacktankArmorLayer",
            "com.simibubi.create.content.equipment.toolbox.ToolboxHandlerClient",
            "com.simibubi.create.content.logistics.AddressEditBoxHelper",
            "com.simibubi.create.content.logistics.stockTicker.StockKeeperRequestScreen",
            "com.simibubi.create.content.redstone.thresholdSwitch.ThresholdSwitchScreen",
            "com.simibubi.create.content.schematics.client.SchematicEditScreen",
            "com.simibubi.create.foundation.events.ClientEvents");

    public CreateFixes(IEventBus modEventBus) {
        modEventBus.addListener(CreateFixes::commonSetup);
        modEventBus.addListener(CreateFixes::loadComplete);
        modEventBus.addListener(CreateFixes::modifyDefaultComponents);
        if (FMLEnvironment.dist.isClient()) {
            apiFix("train_camera", io.github.blaublue1303.createfixes.client.TrainCameraReset::register);
            if (Boolean.getBoolean("createfixes.showcase"))
                io.github.blaublue1303.createfixes.client.ShowcaseClient.register();
        }
        LOGGER.info("Create Bugfixes geladen");
    }

    private static void modifyDefaultComponents(ModifyDefaultComponentsEvent event) {
        apiFix("cardboard_sword", () -> CardboardSwordDurability.apply(event));
    }

    private static void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            // All classes in one go: a mixin whose class is not loaded by then counts as inactive.
            List<String> targets = new ArrayList<>(MIXIN_TARGETS);
            if (FMLEnvironment.dist.isClient())
                targets.addAll(CLIENT_MIXIN_TARGETS);
            CreateFixesMixinPlugin.verifyAll(targets);
            apiFix("brass_tunnel_rotation", Issue9174BrassTunnelRotation::register);
            apiFix("trial_spawner_movement", TrialSpawnerMovement::register);
        });
    }

    /** Last loading step, after all checks and API fixes, so the summary shows the final state of every fix. */
    private static void loadComplete(FMLLoadCompleteEvent event) {
        event.enqueueWork(() -> FixSummary.log(LOGGER));
    }

    /** API fixes that Create's next version contains itself. */
    private static final Set<String> FIXED_IN_NEXT = Set.of("trial_spawner_movement", "cardboard_sword", "train_camera");

    /** Runs a fix that uses Create's API. If this Create version does not have that API, only this fix is skipped. */
    private static void apiFix(String key, Runnable register) {
        if (!FixConfig.isEnabled(key))
            return;
        if (FIXED_IN_NEXT.contains(key) && !CreateVersion.isBetween(null, CreateFixesMixinPlugin.NEXT_CREATE)) {
            FixSummary.apiNotNeeded(key);
            return;
        }
        try {
            register.run();
            FixSummary.apiResult(key, true);
        } catch (LinkageError | RuntimeException e) {
            FixSummary.apiResult(key, false);
            LOGGER.warn("Create Bugfixes: fix '{}' is not available for this Create version", key, e);
        }
    }
}
