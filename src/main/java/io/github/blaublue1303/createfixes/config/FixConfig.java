package io.github.blaublue1303.createfixes.config;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Properties;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.neoforged.fml.loading.FMLPaths;

/**
 * Switches for the single fixes, stored in {@code config/createfixes.properties}.
 *
 * <p>This is a plain properties file and not a NeoForge config, because the mixin plugin has to read it
 * before any mod config is loaded. Changes take effect after a restart.
 *
 * <p>Schalter fuer die einzelnen Fixes. Aenderungen wirken nach einem Neustart.
 */
public final class FixConfig {
	private static final Logger LOGGER = LoggerFactory.getLogger("createfixes");
	private static final String FILE_NAME = "createfixes.properties";

	/** Key, description (English / German). Order = order in the file. */
	private static final Map<String, String> FIXES = new LinkedHashMap<>();
	static {
		FIXES.put("threshold_switch", "Threshold Switch: correct capacity and stack counting, settings survive a missing inventory (#7583, #7688, #9489, #9490) / Threshold Switch: richtige Kapazitaet und Stacks, Einstellungen bleiben ohne Inventar erhalten");
		FIXES.put("sticky_piston_gearbox", "Sticky Mechanical Pistons pull Gearboxes back (#8081) / Sticky Mechanical Piston zieht Gearboxes zurueck");
		FIXES.put("potato_cannon_gravity", "Potato Cannon projectiles obey gravity (#8087) / Potato-Cannon-Geschosse fallen wieder");
		FIXES.put("frogport_own_address", "A Frogport on a Packager keeps packages addressed to itself (#7743) / Frogport auf Packager verschickt keine Pakete an sich selbst");
		FIXES.put("brass_tunnel_rotation", "Rotating schematics or contraptions also rotates Brass Tunnel filters (#9174) / Brass-Tunnel-Filter drehen sich mit");
		FIXES.put("copycat_item_used", "Filling a Copycat counts as using the item (#10890) / Copycat befuellen zaehlt als Item-Benutzung");
		FIXES.put("repackager_dupe", "Re-Packager no longer duplicates or deletes items when repacking orders with recipes (#8082, #8600, #10482) / Re-Packager verdoppelt oder loescht beim Umpacken von Rezept-Bestellungen keine Items mehr");
	}

	private static Properties values;

	private FixConfig() {}

	/** True unless the fix was switched off in the config file. Unknown keys are always on. */
	public static synchronized boolean isEnabled(String fix) {
		if (values == null)
			values = load();
		return !"false".equalsIgnoreCase(values.getProperty(fix, "true").trim());
	}

	public static Iterable<String> keys() {
		return FIXES.keySet();
	}

	private static Properties load() {
		Properties props = new Properties();
		Path file;
		try {
			file = FMLPaths.CONFIGDIR.get().resolve(FILE_NAME);
		} catch (RuntimeException e) {
			// Not running inside FML (e.g. unit tests): everything on.
			return props;
		}
		if (Files.isRegularFile(file)) {
			try (Reader in = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
				props.load(in);
			} catch (IOException | IllegalArgumentException e) {
				LOGGER.warn("Could not read {}, all fixes stay on", file, e);
			}
		}
		// Write the file back with every known key, so new fixes appear in it after an update.
		boolean missing = FIXES.keySet().stream().anyMatch(k -> !props.containsKey(k));
		if (missing || !Files.isRegularFile(file)) {
			try (Writer out = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
				out.write("# Create Bugfixes: switch single fixes off with false. Takes effect after a restart.\n");
				out.write("# Create Bugfixes: einzelne Fixes mit false abschalten. Wirkt nach einem Neustart.\n");
				for (Map.Entry<String, String> e : FIXES.entrySet()) {
					out.write("\n# " + e.getValue() + "\n");
					out.write(e.getKey() + "=" + props.getProperty(e.getKey(), "true").trim() + "\n");
				}
			} catch (IOException e) {
				LOGGER.warn("Could not write {}", file, e);
			}
		}
		return props;
	}
}
