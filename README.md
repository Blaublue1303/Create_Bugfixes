# Create Bugfixes

> **Hinweis zu KI:** Dieses Projekt wurde mit KI-Unterstützung (Claude von Anthropic) erstellt. Recherche, Code, Mixins und Texte stammen zu großen Teilen von der KI und werden von Blaublue1303 geprüft und veröffentlicht.

Ein NeoForge-Addon für **Create 6.0.0 bis 6.0.10** auf **Minecraft 1.21.1**, das bekannte, noch offene Create-Bugs
behebt, ohne Create selbst zu verändern. Die Fixes sind Mixins in Create-Klassen, Registrierungen über
Creates eigene API (`fix/`) oder Daten-Tags.

Was geplant ist und was schon erledigt ist, steht in **[TODO.md](TODO.md)**.

## Stand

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

Beim Serverstart steht im Log ein Block `Create Bugfixes status: …` mit drei Listen:

- **Active:** Der Fix ist aktiv.
- **Switched off in config:** Der Fix wurde in `createfixes.properties` abgeschaltet.
- **Disabled (Create code changed or missing):** Der Fix hat sich selbst abgeschaltet, weil die Create-Stelle
  fehlt oder geändert wurde. Dieser Block ist eine Warnung.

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
- #8082 / #8600 / #10482: Re-Packager behält die Item-Anzahl.

„Ungetestet“ in der Tabelle heißt: Der Mixin greift laut Game-Test, das Verhalten im Spiel ist aber noch nicht ausprobiert.
Der Client-Mixin für den Threshold-Switch-Bildschirm wird vom Server-Test nicht erfasst.

## Abhängigkeiten im Build

- Create kommt über das Modrinth-Maven (`maven.modrinth:create:UjX6dr61` = 6.0.10+mc1.21.1).
- Ponder, Flywheel und Registrate werden nur zum Kompilieren eingebunden; zur Laufzeit liefert Create sie per jarJar mit.
- Gemappt wird mit Mojang-Namen plus Parchment (Parameternamen).

## Einen Fix hinzufügen

1. Bug in einer Testwelt mit nur Create nachstellen.
2. Prüfen, ob er auf `mc1.21.1/dev` (kommendes Create 6.0.11) schon behoben ist.
3. Mixin unter `src/main/java/io/github/blaublue1303/createfixes/mixin/` anlegen, eine Klasse pro Bug, z. B. `Issue7688ThresholdSwitchMixin`.
4. Klasse in `src/main/resources/createfixes.mixins.json` eintragen und in `mixinplugin/CreateFixesMixinPlugin` (`FIX_OF_MIXIN`) dem Schlüssel zuordnen. Die Zielklasse in `CreateFixes.MIXIN_TARGETS` eintragen.
5. Eintrag in `config/FixConfig` (Schlüssel, Create-Issue, Text Englisch und Deutsch). Ohne Eintrag gibt es keinen Schalter, und der Game-Test `configKeysMatchFixes` schlägt fehl.
6. TODO.md, die Tabelle oben und CHANGELOG.md aktualisieren.

## Lizenz

MIT. Create selbst steht ebenfalls unter MIT.
