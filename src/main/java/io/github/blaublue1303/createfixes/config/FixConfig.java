package io.github.blaublue1303.createfixes.config;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Properties;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.neoforged.fml.loading.FMLPaths;

/**
 * Switches for the single fixes, stored in {@code config/createfixes.properties}.
 *
 * <p>This is a plain properties file and not a NeoForge config, because the mixin plugin has to read it
 * before any mod config is loaded. Changes take effect after a restart. The file is rewritten at every
 * start: it always lists every switch with its comments, and keeps the true/false values you set.
 *
 * <p>Schalter fuer die einzelnen Fixes. Aenderungen wirken nach einem Neustart.
 */
public final class FixConfig {

	/**
	 * One switch: config key, the Create issues it fixes, and the description in English and German.
	 */
	public record Fix(String key, String issues, String en, String de) {}

	/** Fixes that are not mixins but use Create's API (see {@code CreateFixes}); they still need a switch. */
	public static final Set<String> API_KEYS = Set.of("brass_tunnel_rotation");

	private static final Logger LOGGER = LoggerFactory.getLogger("createfixes");
	private static final String FILE_NAME = "createfixes.properties";

	/** Order = order in the file. Keys must match {@code CreateFixesMixinPlugin} and {@link #API_KEYS}. */
	private static final List<Fix> FIXES = List.of(
		new Fix("threshold_switch", "#7583, #7688, #9489, #9490",
			"Threshold Switch: correct capacity and stack counting, settings survive a missing inventory",
			"Threshold Switch: richtige Kapazitaet und Stack-Zaehlung, Einstellungen bleiben ohne Inventar erhalten"),
		new Fix("sticky_piston_gearbox", "#8081",
			"Sticky Mechanical Pistons pull Gearboxes back",
			"Sticky Mechanical Piston zieht Gearboxen zurueck"),
		new Fix("potato_cannon_gravity", "#8087",
			"Potato Cannon projectiles obey gravity again",
			"Potato-Cannon-Geschosse fallen wieder"),
		new Fix("frogport_own_address", "#7743",
			"A Frogport on a Packager no longer sends packages addressed to itself",
			"Frogport auf einem Packager schickt keine Pakete mehr an sich selbst"),
		new Fix("brass_tunnel_rotation", "#9174",
			"Rotating schematics or contraptions also rotates Brass Tunnel filters",
			"Drehen von Schematics oder Contraptions dreht die Brass-Tunnel-Filter mit"),
		new Fix("copycat_item_used", "#10890",
			"Filling a Copycat counts as using the item (auto-refill mods)",
			"Copycat befuellen zaehlt als Item-Benutzung (Auto-Refill-Mods)"),
		new Fix("repackager_dupe", "#8082, #8600, #10482",
			"Re-Packager no longer duplicates or deletes items when repacking orders with recipes",
			"Re-Packager verdoppelt oder loescht beim Umpacken von Rezept-Bestellungen keine Items mehr"));

	private static Properties values;

	private FixConfig() {}

	/** True unless the fix was switched off in the config file. Unknown keys are always on. */
	public static synchronized boolean isEnabled(String fix) {
		if (values == null)
			values = load();
		return isOn(values, fix);
	}

	public static Iterable<String> keys() {
		return FIXES.stream().map(Fix::key).toList();
	}

	/** All switches in file order, for the start-up summary and the tests. */
	public static List<Fix> fixes() {
		return FIXES;
	}

	private static boolean isOn(Properties props, String fix) {
		return !"false".equalsIgnoreCase(props.getProperty(fix, "true").trim());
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
		for (Fix f : FIXES) {
			String value = props.getProperty(f.key(), "true").trim();
			if (!value.equalsIgnoreCase("true") && !value.equalsIgnoreCase("false"))
				LOGGER.warn("createfixes.properties: '{}={}' is neither true nor false, the fix stays on", f.key(), value);
		}
		write(file, props);
		return props;
	}

	private static void write(Path file, Properties props) {
		StringBuilder sb = new StringBuilder();
		sb.append("# Create Bugfixes: switch single fixes off with false. Takes effect after a restart.\n");
		sb.append("# Create Bugfixes: einzelne Fixes mit false abschalten. Wirkt nach einem Neustart.\n");
		sb.append("# This file is rewritten at every start; your true/false values are kept.\n");
		sb.append("# Diese Datei wird bei jedem Start neu geschrieben; deine true/false-Werte bleiben erhalten.\n");
		for (Fix f : FIXES) {
			sb.append('\n');
			sb.append("# ").append(f.en()).append('\n');
			sb.append("# ").append(f.de()).append('\n');
			sb.append("# Create issue: ").append(f.issues()).append('\n');
			sb.append(f.key()).append('=').append(isOn(props, f.key()) ? "true" : "false").append('\n');
		}
		try {
			Files.writeString(file, sb.toString(), StandardCharsets.UTF_8);
		} catch (IOException e) {
			LOGGER.warn("Could not write {}", file, e);
		}
	}
}
