package io.github.blaublue1303.createfixes;

import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;

/**
 * Einstiegspunkt von Create Bugfixes.
 *
 * <p>Mit KI-Unterstuetzung (Claude von Anthropic) erstellt.
 *
 * Die eigentlichen Fixes liegen als Mixins in {@code io.github.blaublue1303.createfixes.mixin}
 * (eine Klasse pro Create-Issue) oder als Daten-Tags unter {@code src/main/resources/data}.
 * Die Liste der geplanten Fixes steht in TODO.md.
 */
@Mod(CreateFixes.MOD_ID)
public final class CreateFixes {
    public static final String MOD_ID = "createfixes";
    public static final Logger LOGGER = LogUtils.getLogger();

    public CreateFixes(IEventBus modEventBus) {
        LOGGER.info("Create Bugfixes geladen");
    }
}
