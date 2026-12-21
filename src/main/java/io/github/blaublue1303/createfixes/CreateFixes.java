package io.github.blaublue1303.createfixes;

import com.mojang.logging.LogUtils;
import io.github.blaublue1303.createfixes.config.FixConfig;
import io.github.blaublue1303.createfixes.config.FixSummary;
import io.github.blaublue1303.createfixes.fix.Issue9174BrassTunnelRotation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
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
    public static final java.util.List<String> MIXIN_TARGETS = java.util.List.of(
            "com.simibubi.create.content.redstone.thresholdSwitch.ThresholdSwitchBlockEntity",
            "com.simibubi.create.content.equipment.potatoCannon.PotatoProjectileEntity",
            "com.simibubi.create.content.contraptions.piston.PistonContraption",
            "com.simibubi.create.content.decoration.copycat.CopycatBlock",
            "com.simibubi.create.content.logistics.packagePort.frogport.FrogportBlockEntity",
            "com.simibubi.create.content.logistics.packager.repackager.PackageRepackageHelper");

    public CreateFixes(IEventBus modEventBus) {
        modEventBus.addListener(CreateFixes::commonSetup);
        if (net.neoforged.fml.loading.FMLEnvironment.dist.isClient()
                && Boolean.getBoolean("createfixes.showcase")) {
            io.github.blaublue1303.createfixes.client.ShowcaseClient.register();
        }
        LOGGER.info("Create Bugfixes geladen");
    }

    private static void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            io.github.blaublue1303.createfixes.mixinplugin.CreateFixesMixinPlugin.verifyAll(MIXIN_TARGETS);
            if (FixConfig.isEnabled("brass_tunnel_rotation")) {
                try {
                    Issue9174BrassTunnelRotation.register();
                    FixSummary.apiResult("brass_tunnel_rotation", true);
                } catch (LinkageError | RuntimeException e) {
                    // Older or newer Create without this API: only this fix is skipped.
                    FixSummary.apiResult("brass_tunnel_rotation", false);
                    LOGGER.warn("Create Bugfixes: Brass Tunnel rotation fix (#9174) is not available for this Create version", e);
                }
            }
            // After all checks, so the summary shows the final state of every fix.
            FixSummary.log(LOGGER);
        });
    }
}
