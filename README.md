# Create Bugfixes

> **Hinweis zu KI:** Dieses Projekt wurde mit KI-Unterstützung (Claude von Anthropic) erstellt. Recherche, Code, Mixins und Texte stammen zu großen Teilen von der KI und werden von Blaublue1303 geprüft und veröffentlicht.

Ein NeoForge-Addon für **Create 6.0.0 bis 6.0.10** auf **Minecraft 1.21.1**, das bekannte, noch offene Create-Bugs
behebt, ohne Create selbst zu verändern. Die Fixes sind Mixins in Create-Klassen, Registrierungen über
Creates eigene API (`fix/`) oder Daten-Tags.

Was geplant ist und was schon erledigt ist, steht in **[TODO.md](TODO.md)**.

## Stand

Bei den Fixes ab Version 0.4.0 steht in der Spalte „Problem“, was jetzt anders ist. „ab 6.0.7“ heißt: Ältere Create-Versionen
haben diesen Code noch nicht, dort bleibt der Fix aus. Viele dieser Fehler hat das Create-Team im Entwicklungszweig für 6.0.11
schon behoben; solche Fixes schalten sich ab Create 6.0.11 von selbst ab.

| Create-Issue | Problem | Status | Config-Schlüssel |
|---|---|---|---|
| [#10674](https://github.com/Creators-of-Create/Create/issues/10674) | Controller Rail fehlt im Tag `#minecraft:rails` | ✅ per Item-Tag | kein Schalter (Data-Tag) |
| [#7583](https://github.com/Creators-of-Create/Create/issues/7583), [#7688](https://github.com/Creators-of-Create/Create/issues/7688), [#9489](https://github.com/Creators-of-Create/Create/issues/9489), [#9490](https://github.com/Creators-of-Create/Create/issues/9490) | Threshold Switch: Werte falsch bei fehlendem Inventar, nicht stapelbaren Items und im Modus „Stacks“ | ✅ Mixin (Game-Test im Repo) | `threshold_switch` |
| [#8081](https://github.com/Creators-of-Create/Create/issues/8081) | Sticky Mechanical Piston zieht Gearboxen nicht zurück | ✅ Mixin (ungetestet) | `sticky_piston_gearbox` |
| [#8087](https://github.com/Creators-of-Create/Create/issues/8087) | Potato-Cannon-Projektile ignorieren die Schwerkraft | ✅ Mixin (ungetestet) | `potato_cannon_gravity` |
| [#7743](https://github.com/Creators-of-Create/Create/issues/7743) | Frogport auf einem Packager schickt Packages mit eigener Adresse los | ✅ Mixin (ungetestet) | `frogport_own_address` |
| [#9174](https://github.com/Creators-of-Create/Create/issues/9174) | Schematic-Rotation dreht die Filter von Brass Tunnels nicht mit | ✅ Create-API, kein Mixin (Game-Test im Repo) | `brass_tunnel_rotation` |
| [#10890](https://github.com/Creators-of-Create/Create/issues/10890) | Copycat befüllen zählt nicht als „Item benutzt“ (Auto-Refill-Mods) | ✅ Mixin (Game-Test im Repo) | `copycat_item_used` |
| [#8082](https://github.com/Creators-of-Create/Create/issues/8082), [#8600](https://github.com/Creators-of-Create/Create/issues/8600), [#10482](https://github.com/Creators-of-Create/Create/issues/10482) | Re-Packager verdoppelt oder löscht Items bei Bestellungen mit Rezepten | ✅ Mixin (Game-Test im Repo) | `repackager_dupe` |
| [#9987](https://github.com/Creators-of-Create/Create/issues/9987), [#10486](https://github.com/Creators-of-Create/Create/issues/10486) | Factory Gauges bestellen nicht mehr zu viel, weil der Bestand kurz als 0 gelesen oder eine Lieferung doppelt gezählt wird | ✅ Mixin (Game-Test im Repo) | `gauge_over_request` |
| [#10426](https://github.com/Creators-of-Create/Create/issues/10426) | Packager verliert sein Paket nicht mehr, wenn eine andere Mod 0 Items anfragt | ✅ Mixin (Game-Test im Repo) | `packager_zero_request` |
| [#10747](https://github.com/Creators-of-Create/Create/issues/10747) | Items, die beim Auspacken nicht ins Lager passen, fallen auf den Boden statt zu verschwinden (ab 6.0.2) | ✅ Mixin (Game-Test im Repo) | `unpack_overflow` |
| [#9288](https://github.com/Creators-of-Create/Create/issues/9288) | Wird ein Frogport beim Fangen abgebaut, fällt das Paket heraus statt zu verschwinden | ✅ Mixin (Game-Test im Repo) | `frogport_break_drop` |
| [PR #10541](https://github.com/Creators-of-Create/Create/pull/10541) | Voller Millstone hält an, statt Items ins Nichts zu mahlen | ✅ Mixin (Game-Test im Repo) | `millstone_full_output` |
| [#7724](https://github.com/Creators-of-Create/Create/issues/7724) | Mischen und Pressen gibt leere Eimer, Flaschen und Schüsseln zurück | ✅ Mixin (Game-Test im Repo) | `basin_remainder` |
| [#8761](https://github.com/Creators-of-Create/Create/issues/8761) | Toolboxen lassen sich wieder aus Lagersystemen anfordern (gleiche Toolboxen werden erkannt) (ab 6.0.6) | ✅ Mixin (Game-Test im Repo) | `toolbox_in_vault` |
| [#8007](https://github.com/Creators-of-Create/Create/issues/8007), [#7681](https://github.com/Creators-of-Create/Create/issues/7681) | Leerer Weighted Ejector nimmt einen ganzen Stack an und funktioniert mit Brass Funnels | ✅ Mixin (Game-Test im Repo) | `ejector_input` |
| [PR #10395](https://github.com/Creators-of-Create/Create/pull/10395) | Weighted Ejector funktioniert auch weit weg vom Weltmittelpunkt | ✅ Mixin (ungetestet) | `ejector_position` |
| [PR #9891](https://github.com/Creators-of-Create/Create/pull/9891) | Funnel am Bandende vor vollem Vault hält das Band an, statt Items durchzulassen | ✅ Mixin (ungetestet) | `belt_funnel_blocking` |
| [PR #10843](https://github.com/Creators-of-Create/Create/pull/10843), [PR #9294](https://github.com/Creators-of-Create/Create/pull/9294) | Leere Sperrlisten-Filter lassen alles durch (ab 6.0.7) | ✅ Mixin (Game-Test im Repo) | `empty_filters` |
| [PR #10141](https://github.com/Creators-of-Create/Create/pull/10141), [PR #10026](https://github.com/Creators-of-Create/Create/pull/10026) | Smart Observer: kein Absturz, wenn Tank oder Kessel verschwindet, gefüllte Shulkerboxen passen zu Filtern | ✅ Mixin (Game-Test im Repo) | `smart_observer` |
| [PR #10351](https://github.com/Creators-of-Create/Create/pull/10351) | Befüllen per Hand am Tank rechnet mit einem Item statt mit dem ganzen Stack | ✅ Mixin (ungetestet) | `fill_item_stack` |
| [#10761](https://github.com/Creators-of-Create/Create/issues/10761) | Zwei Ventilatoren mit verschiedenen Effekten setzen sich auf Bändern und Depots nicht mehr zurück | ✅ Mixin (Game-Test im Repo) | `fan_progress` |
| [#10669](https://github.com/Creators-of-Create/Create/issues/10669) | Mechanical Plough hört nicht mehr nach 1561 Benutzungen auf | ✅ Mixin (Game-Test im Repo) | `plough_breaking` |
| [PR #10742](https://github.com/Creators-of-Create/Create/pull/10742) | Tree Fertilizer lässt den Setzling nicht mehr zusätzlich fallen (ab 6.0.9) | ✅ Mixin (Game-Test im Repo) | `tree_fertilizer_drops` |
| [#10587](https://github.com/Creators-of-Create/Create/issues/10587) | Mechanical Drills zerstören keine Erfahrungskugeln mehr | ✅ Mixin (Game-Test im Repo) | `drill_experience` |
| [PR #10151](https://github.com/Creators-of-Create/Create/pull/10151) | Desk Bell bleibt nach einem Neustart nicht mehr gedrückt | ✅ Mixin (Game-Test im Repo) | `desk_bell_timer` |
| [PR #10471](https://github.com/Creators-of-Create/Create/pull/10471) | Stock-Keeper-Fenster: Server und Client benutzen dasselbe Menü | ✅ Mixin (Game-Test im Repo) | `stock_keeper_menu` |
| [PR #10456](https://github.com/Creators-of-Create/Create/pull/10456) | Die Spawner-Einstellung für Contraptions gilt auch für Trial Spawner | ✅ Create-API (Game-Test im Repo) | `trial_spawner_movement` |
| [PR #10136](https://github.com/Creators-of-Create/Create/pull/10136) | Cardboard Sword geht nicht kaputt | ✅ Create-API (Game-Test im Repo) | `cardboard_sword` |
| [#10834](https://github.com/Creators-of-Create/Create/issues/10834) | Explosionen ignorieren Super Glue (weniger Lag) | ✅ Mixin (Game-Test im Repo) | `glue_explosion_lag` |
| [#10218](https://github.com/Creators-of-Create/Create/issues/10218) | Kein Absturz, wenn ein Wesen genau in der Mitte eines Contraption-Blocks steht (nur 6.0.10) | ✅ Mixin (Game-Test im Repo) | `contraption_collision_crash` |
| [PR #10721](https://github.com/Creators-of-Create/Create/pull/10721) | Kein Serverfehler beim Umsetzen eines Zuges, den es nicht mehr gibt | ✅ Mixin (Game-Test im Repo) | `train_relocation_crash` |
| [deb9ff3](https://github.com/Creators-of-Create/Create/commit/deb9ff3) | Paketadressen werden schneller verglichen (weniger Serverlast) | ✅ Mixin (Game-Test im Repo) | `address_match_cache` |
| [#10809](https://github.com/Creators-of-Create/Create/issues/10809) | Kein Absturz bei Mittelklick auf ein Wesen ohne Item neben einer Toolbox | ✅ Mixin (ungetestet) | `toolbox_pick_crash` |
| [PR #10741](https://github.com/Creators-of-Create/Create/pull/10741) | Kameraabstand vom Zug wird beim Verlassen der Welt zurückgesetzt | ✅ Create-API (ungetestet) | `train_camera` |
| [PR #10696](https://github.com/Creators-of-Create/Create/pull/10696) | Schematic-Koordinaten mit Leerzeichen lassen sich einfügen | ✅ Mixin (ungetestet) | `schematic_paste` |
| [#10209](https://github.com/Creators-of-Create/Create/issues/10209) | Kein Fehler, wenn eine Create-Taste nicht belegt ist | ✅ Mixin (ungetestet) | `unbound_keys` |
| [PR #10165](https://github.com/Creators-of-Create/Create/pull/10165) | Getragene Backtanks glänzen nur, wenn sie verzaubert sind (nur 6.0.10) | ✅ Mixin (ungetestet) | `backtank_glint` |
| [#9828](https://github.com/Creators-of-Create/Create/issues/9828) | Zuganzeige liegt über der Erfahrungsstufe (nur 6.0.10) | ✅ Mixin (ungetestet) | `train_hud_layer` |
| [a2a71da](https://github.com/Creators-of-Create/Create/commit/a2a71da) | Materialliste rechnet mit der echten Stackgröße | ✅ Mixin (ungetestet) | `material_checklist` |
| [#9302](https://github.com/Creators-of-Create/Create/issues/9302), [#9765](https://github.com/Creators-of-Create/Create/issues/9765) | Schnelles Klicken auf eine Chain-Conveyor-Verbindung verdoppelt keine Ketten mehr | ✅ Mixin (Game-Test im Repo) | `chain_dupe` |
| [#9799](https://github.com/Creators-of-Create/Create/issues/9799) | Pakete verdoppeln sich nicht mehr, wenn eine Postbox von der Station wegbewegt wird | ✅ Mixin (Game-Test im Repo) | `postbox_dupe` |
| [#10247](https://github.com/Creators-of-Create/Create/issues/10247) | Toolboxen überstehen Explosionen immer, samt Inhalt | ✅ Mixin (Game-Test im Repo) | `toolbox_explosion` |
| [#10408](https://github.com/Creators-of-Create/Create/issues/10408), [#8135](https://github.com/Creators-of-Create/Create/issues/8135) | Packager wird gespeichert, auch wenn sich der gemerkte Bestand nicht schreiben lässt | ✅ Mixin (Game-Test im Repo) | `packager_save` |
| [#10054](https://github.com/Creators-of-Create/Create/issues/10054) | Bestellungen mit demselben Item in mehreren Slots kommen vollständig an, wenn mehrere Packager es haben (ab 6.0.3) | ✅ Mixin (Game-Test im Repo) | `repeated_items` |
| [#10922](https://github.com/Creators-of-Create/Create/issues/10922) | Factory Gauges lassen sich an jeder Seite eines vorhandenen Gauges ansetzen | ✅ Mixin (Game-Test im Repo) | `gauge_side_click` |
| [#10292](https://github.com/Creators-of-Create/Create/issues/10292), [#9416](https://github.com/Creators-of-Create/Create/issues/9416) | Ventilatoren blasen in jeder Richtung an Drills und Kolben vorbei, nicht nur in manchen | ✅ Mixin (Game-Test im Repo) | `fan_direction` |
| [#9381](https://github.com/Creators-of-Create/Create/issues/9381) | Deployer bauen Schildkröteneier einzeln ab, wie Spieler | ✅ Mixin (Game-Test im Repo) | `turtle_eggs` |
| [#10459](https://github.com/Creators-of-Create/Create/issues/10459) | Abgebautes Eis wird auch mit ausgeschalteter Spielregel doTileDrops zu Wasser | ✅ Mixin (Game-Test im Repo) | `ice_without_drops` |
| [#10289](https://github.com/Creators-of-Create/Create/issues/10289) | Diving Helmet gibt auch dann Luft, wenn man unter Wasser Lava berührt (ab 6.0.7) | ✅ Mixin (Game-Test im Repo) | `diving_helmet_lava` |
| [#10530](https://github.com/Creators-of-Create/Create/issues/10530) | Der Server prüft, was das Dreh-Menü des Schraubenschlüssels ändern darf | ✅ Mixin (Game-Test im Repo) | `wrench_menu_check` |
| [#10862](https://github.com/Creators-of-Create/Create/issues/10862) | Rezepte aus einem endlosen Lager bestellen friert das Spiel nicht mehr ein (ab 6.0.6) | ✅ Mixin (ungetestet) | `endless_ingredients` |
| [#10166](https://github.com/Creators-of-Create/Create/issues/10166) | Auf Servern werden nur Adressen von Clipboards in der Nähe vorgeschlagen | ✅ Mixin (ungetestet) | `clipboard_addresses` |
| alle weiteren | siehe [TODO.md](TODO.md) | offen | – |

"Ungetestet" heißt: Der Mixin greift laut Game-Test, das Verhalten im Spiel ist noch nicht ausprobiert.
"Game-Test im Repo" heißt: Der Test existiert, das Ergebnis steht im CI-Lauf.

## Screenshots

Automatisch aufgenommen vom Showcase-Lauf (`.github/workflows/showcase.yml`, `ShowcaseClient`), Bilder auch für die CurseForge-Galerie.

![Threshold Switch an einer Truhe](docs/screenshots/createfixes-scene.png)
![Stacks-Modus zählt echte Stacks](docs/screenshots/createfixes-threshold-switch.png)

## Voraussetzungen

- Minecraft 1.21.1
- NeoForge 21.1 (jede Version, die Create akzeptiert; Create 6.0.10 verlangt 21.1.219 oder neuer)
- Create 6.0.0 bis 6.0.10 (jede 6.0.x-Version wird im CI getestet, Workflow `create-compat.yml`)

Die Mod muss auf Server **und** Client installiert sein, sobald sie Client-Fixes enthält.
Reine Server-Fixes funktionieren auch nur auf dem Server.

## Fixes abschalten

Beim ersten Start legt die Mod `config/createfixes.properties` an und schreibt sie bei jedem Start neu. Jeder Fix
hat dort einen Kommentar auf Englisch und Deutsch, die Create-Issue-Nummer und eine Zeile
`<config-schlüssel>=true`. Mit `false` bleibt der Fix aus (Neustart nötig), etwa wenn jemand das alte Verhalten
des Threshold Switch will. Deine true/false-Werte bleiben beim Neuschreiben erhalten.

Die Schlüssel stehen in der Tabelle oben. Ein Wert, der weder `true` noch `false` ist, wird im Log gemeldet
und wie `true` behandelt.

Passt ein Fix nach einem Create-Update nicht mehr, startet das Spiel trotzdem: Der Fix schaltet sich ab und
eine Warnung im Log nennt ihn.

### Start-up-Zusammenfassung im Log

Beim Serverstart steht im Log ein Block `Create Bugfixes status: …` mit diesen Listen:

- **Active:** Der Fix ist aktiv.
- **Switched off in config:** Der Fix wurde in `createfixes.properties` abgeschaltet.
- **Disabled (Create code changed or missing):** Der Fix hat sich selbst abgeschaltet, weil die Create-Stelle
  fehlt oder geändert wurde. Dieser Block ist eine Warnung.
- **Not needed:** Diese Create-Version hat den Fehler nicht (Code noch nicht da oder schon behoben).
- **Client only:** Der Fix wirkt nur im Spielclient, auf dem Server ist er aus.

## Bauen

Java 21 wird benötigt.

```bash
./gradlew build          # Jar landet in build/libs/
./gradlew runClient      # Testclient mit Create
./gradlew runServer      # Testserver mit Create
```

Veröffentlichen auf GitHub und CurseForge: siehe [docs/CURSEFORGE-SETUP.md](docs/CURSEFORGE-SETUP.md).

Jeder Push baut die Mod außerdem per GitHub Actions; das fertige Jar hängt dann als Artefakt am Workflow-Lauf.

## Automatische Tests

`./gradlew runGameTestServer` startet einen Server ohne Fenster, führt die Game-Tests aus
`src/main/java/.../gametest/` aus und beendet sich wieder. Das läuft bei jedem Push im CI mit und prüft:

- dass alle Server-Mixins noch auf Create passen (jede Zielklasse wird geladen; ein Mixin, der nicht mehr greift, lässt den Test scheitern),
- dass jeder Schlüssel in `createfixes.properties` zu einem vorhandenen Fix gehört und jeder Fix einen Schlüssel hat,
- #10890: Copycat befüllen erhöht `Stats.ITEM_USED`,
- #9174: Ein gedrehter Brass Tunnel nimmt seine Filter mit,
- #7688 / #9490: Threshold Switch zählt echte Stacks,
- #8082 / #8600 / #10482: Re-Packager behält die Item-Anzahl,
- das Verhalten der Fixes ab 0.4.0, die in der Tabelle „Game-Test im Repo“ haben (`FixBehaviourGameTests`, `MoreFixGameTests`).

„Ungetestet“ in der Tabelle heißt: Der Mixin greift laut Game-Test, das Verhalten im Spiel ist aber noch nicht ausprobiert.
Die Client-Mixins werden vom Server-Test nicht erfasst.

## Abhängigkeiten im Build

- Create kommt über das Modrinth-Maven (`maven.modrinth:create:UjX6dr61` = 6.0.10+mc1.21.1).
- Ponder, Flywheel und Registrate werden nur zum Kompilieren eingebunden; zur Laufzeit liefert Create sie per jarJar mit.
- Gemappt wird mit Mojang-Namen plus Parchment (Parameternamen).

## Einen Fix hinzufügen

1. Bug in einer Testwelt mit nur Create nachstellen.
2. Prüfen, ob er auf `mc1.21.1/dev` (kommendes Create 6.0.11) schon behoben ist.
3. Mixin unter `src/main/java/io/github/blaublue1303/createfixes/mixin/` anlegen, eine Klasse pro Bug, z. B. `Issue7688ThresholdSwitchMixin`.
4. Klasse in `src/main/resources/createfixes.mixins.json` eintragen und in `mixinplugin/CreateFixesMixinPlugin` (`FIX_OF_MIXIN`) dem Schlüssel und den betroffenen Create-Versionen zuordnen (`fix` = noch offen, `untilNext` = ab 6.0.11 behoben, mit erster betroffener Version). Die Zielklasse in `CreateFixes.MIXIN_TARGETS` eintragen.
5. Eintrag in `config/FixConfig` (Schlüssel, Create-Issue, Text Englisch und Deutsch). Ohne Eintrag gibt es keinen Schalter, und der Game-Test `configKeysMatchFixes` schlägt fehl.
6. TODO.md, die Tabelle oben und CHANGELOG.md aktualisieren.

## Lizenz

MIT. Create selbst steht ebenfalls unter MIT.
