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
	public static final Set<String> API_KEYS = Set.of("brass_tunnel_rotation", "trial_spawner_movement",
		"cardboard_sword", "train_camera");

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
			"Re-Packager verdoppelt oder loescht beim Umpacken von Rezept-Bestellungen keine Items mehr"),
		new Fix("gauge_over_request", "#9987, #10486",
			"Factory Gauges no longer order too much because stock is read as 0 for a moment or arrivals are counted twice",
			"Factory Gauges bestellen nicht mehr zu viel, weil der Bestand kurz als 0 gelesen oder eine Lieferung doppelt gezaehlt wird"),
		new Fix("packager_zero_request", "#10426",
			"A Packager no longer loses its package when another mod asks it for 0 items",
			"Packager verliert sein Paket nicht mehr, wenn eine andere Mod 0 Items anfragt"),
		new Fix("unpack_overflow", "#10747",
			"Items that do not fit when a Packager unpacks are dropped instead of deleted",
			"Items, die beim Auspacken nicht ins Lager passen, fallen auf den Boden statt zu verschwinden"),
		new Fix("frogport_break_drop", "#9288",
			"Breaking a Frogport while it catches a package drops the package instead of deleting it",
			"Wird ein Frogport beim Fangen abgebaut, faellt das Paket heraus statt zu verschwinden"),
		new Fix("millstone_full_output", "PR #10541",
			"A full Millstone stops instead of grinding items into nothing",
			"Voller Millstone haelt an, statt Items ins Nichts zu mahlen"),
		new Fix("basin_remainder", "#7724",
			"Mixing and packing recipes give empty buckets, bottles and bowls back",
			"Mischen und Pressen gibt leere Eimer, Flaschen und Schuesseln zurueck"),
		new Fix("toolbox_in_vault", "#8761",
			"Toolboxes can be taken out of logistics systems again (equal toolboxes are recognised)",
			"Toolboxen lassen sich wieder aus Lagersystemen anfordern (gleiche Toolboxen werden erkannt)"),
		new Fix("ejector_input", "#8007, #7681",
			"An empty Weighted Ejector accepts a whole stack and works with Brass Funnels",
			"Leerer Weighted Ejector nimmt einen ganzen Stack an und funktioniert mit Brass Funnels"),
		new Fix("ejector_position", "PR #10395",
			"Weighted Ejectors work far away from the world centre",
			"Weighted Ejector funktioniert auch weit weg vom Weltmittelpunkt"),
		new Fix("belt_funnel_blocking", "PR #9891",
			"A belt funnel in front of a full vault stops the belt instead of letting items pass",
			"Funnel am Bandende vor vollem Vault haelt das Band an, statt Items durchzulassen"),
		new Fix("empty_filters", "PR #10843, PR #9294",
			"Empty deny-list filters let everything through",
			"Leere Sperrlisten-Filter lassen alles durch"),
		new Fix("smart_observer", "PR #10141, PR #10026",
			"Smart Observer: no crash when an observed tank or cauldron goes away, filled Shulker Boxes match filters",
			"Smart Observer: kein Absturz, wenn Tank oder Kessel verschwindet, gefuellte Shulkerboxen passen zu Filtern"),
		new Fix("fill_item_stack", "PR #10351",
			"Filling an item from a tank by hand asks for the amount of one item, not of the stack",
			"Befuellen per Hand am Tank rechnet mit einem Item statt mit dem ganzen Stack"),
		new Fix("fan_progress", "#10761",
			"Two fans with different effects no longer reset each other's progress on belts and depots",
			"Zwei Ventilatoren mit verschiedenen Effekten setzen sich auf Baendern und Depots nicht mehr zurueck"),
		new Fix("plough_breaking", "#10669",
			"Mechanical Ploughs no longer stop working after 1561 uses",
			"Mechanical Plough hoert nicht mehr nach 1561 Benutzungen auf"),
		new Fix("tree_fertilizer_drops", "PR #10742",
			"Tree Fertilizer no longer drops the sapling as an extra item",
			"Tree Fertilizer laesst den Setzling nicht mehr zusaetzlich fallen"),
		new Fix("drill_experience", "#10587",
			"Mechanical Drills no longer destroy experience orbs",
			"Mechanical Drills zerstoeren keine Erfahrungskugeln mehr"),
		new Fix("desk_bell_timer", "PR #10151",
			"A Desk Bell no longer stays pressed after a restart",
			"Desk Bell bleibt nach einem Neustart nicht mehr gedrueckt"),
		new Fix("stock_keeper_menu", "PR #10471",
			"Stock Keeper window: server and client use the same menu",
			"Stock-Keeper-Fenster: Server und Client benutzen dasselbe Menue"),
		new Fix("trial_spawner_movement", "PR #10456",
			"The spawner movement setting also covers Trial Spawners",
			"Die Spawner-Einstellung fuer Contraptions gilt auch fuer Trial Spawner"),
		new Fix("cardboard_sword", "PR #10136",
			"The Cardboard Sword does not break",
			"Cardboard Sword geht nicht kaputt"),
		new Fix("glue_explosion_lag", "#10834",
			"Explosions ignore Super Glue (less lag)",
			"Explosionen ignorieren Super Glue (weniger Lag)"),
		new Fix("contraption_collision_crash", "#10218",
			"No crash when an entity is exactly in the centre of a contraption block",
			"Kein Absturz, wenn ein Wesen genau in der Mitte eines Contraption-Blocks steht"),
		new Fix("train_relocation_crash", "PR #10721",
			"No server error when a train is moved that no longer exists",
			"Kein Serverfehler beim Umsetzen eines Zuges, den es nicht mehr gibt"),
		new Fix("address_match_cache", "Create commit deb9ff3",
			"Package addresses are compared faster (less server load)",
			"Paketadressen werden schneller verglichen (weniger Serverlast)"),
		new Fix("toolbox_pick_crash", "#10809",
			"No crash when picking an entity without an item near a Toolbox",
			"Kein Absturz bei Mittelklick auf ein Wesen ohne Item neben einer Toolbox"),
		new Fix("train_camera", "PR #10741",
			"The train camera distance is reset when leaving a world",
			"Kameraabstand vom Zug wird beim Verlassen der Welt zurueckgesetzt"),
		new Fix("schematic_paste", "PR #10696",
			"Schematic coordinates with spaces can be pasted",
			"Schematic-Koordinaten mit Leerzeichen lassen sich einfuegen"),
		new Fix("unbound_keys", "#10209",
			"No error when a Create key is not bound",
			"Kein Fehler, wenn eine Create-Taste nicht belegt ist"),
		new Fix("backtank_glint", "PR #10165",
			"Worn Backtanks only shine when enchanted",
			"Getragene Backtanks glaenzen nur, wenn sie verzaubert sind"),
		new Fix("train_hud_layer", "#9828",
			"The train display is drawn above the experience level",
			"Zuganzeige liegt ueber der Erfahrungsstufe"),
		new Fix("material_checklist", "Create commit a2a71da",
			"Material Checklist counts stacks with the real stack size",
			"Materialliste rechnet mit der echten Stackgroesse"),
		new Fix("chain_dupe", "#9302, #9765",
			"Clicking a Chain Conveyor connection quickly no longer duplicates chains",
			"Schnelles Klicken auf eine Chain-Conveyor-Verbindung verdoppelt keine Ketten mehr"),
		new Fix("postbox_dupe", "#9799",
			"Packages are no longer duplicated by moving a Postbox away from its station",
			"Pakete verdoppeln sich nicht mehr, wenn eine Postbox von der Station wegbewegt wird"),
		new Fix("toolbox_explosion", "#10247",
			"Toolboxes always survive explosions with their contents",
			"Toolboxen ueberstehen Explosionen immer, samt Inhalt"),
		new Fix("packager_save", "#10408, #8135",
			"A Packager is saved even if its remembered stock cannot be written",
			"Packager wird gespeichert, auch wenn sich der gemerkte Bestand nicht schreiben laesst"),
		new Fix("repeated_items", "#10054",
			"Orders with the same item in several slots arrive complete when several Packagers have it",
			"Bestellungen mit demselben Item in mehreren Slots kommen vollstaendig an, wenn mehrere Packager es haben"),
		new Fix("gauge_side_click", "#10922",
			"Factory Gauges can be added by clicking any side of an existing one",
			"Factory Gauges lassen sich an jeder Seite eines vorhandenen Gauges ansetzen"),
		new Fix("fan_direction", "#10292, #9416",
			"Fans blow past Drills and Pistons in every direction, not only in some",
			"Ventilatoren blasen in jeder Richtung an Drills und Kolben vorbei, nicht nur in manchen"),
		new Fix("turtle_eggs", "#9381",
			"Deployers break Turtle Eggs one after the other, like players",
			"Deployer bauen Schildkroeteneier einzeln ab, wie Spieler"),
		new Fix("ice_without_drops", "#10459",
			"Drilled ice turns into water even when the game rule doTileDrops is off",
			"Abgebautes Eis wird auch mit ausgeschalteter Spielregel doTileDrops zu Wasser"),
		new Fix("diving_helmet_lava", "#10289",
			"The Diving Helmet still gives air when you touch lava under water",
			"Diving Helmet gibt auch dann Luft, wenn man unter Wasser Lava beruehrt"),
		new Fix("wrench_menu_check", "#10530",
			"The server checks what the wrench rotation menu may change",
			"Der Server prueft, was das Dreh-Menue des Schraubenschluessels aendern darf"),
		new Fix("endless_ingredients", "#10862",
			"Ordering recipes from an endless stock no longer freezes the game",
			"Rezepte aus einem endlosen Lager bestellen friert das Spiel nicht mehr ein"),
		new Fix("clipboard_addresses", "#10166",
			"On servers, only addresses of nearby Clipboards are suggested",
			"Auf Servern werden nur Adressen von Clipboards in der Naehe vorgeschlagen"));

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
			sb.append("# Create issue or pull request: ").append(f.issues()).append('\n');
			sb.append(f.key()).append('=').append(isOn(props, f.key()) ? "true" : "false").append('\n');
		}
		try {
			Files.writeString(file, sb.toString(), StandardCharsets.UTF_8);
		} catch (IOException e) {
			LOGGER.warn("Could not write {}", file, e);
		}
	}
}
