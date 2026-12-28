# To-Do: Create-Bugs, die dieses Addon fixen soll

> **Hinweis zu KI:** Dieses Projekt wurde mit KI-Unterstützung (Claude von Anthropic) erstellt. Recherche, Code, Mixins und Texte stammen zu großen Teilen von der KI und werden von Blaublue1303 geprüft und veröffentlicht.

Stand der Recherche: 22.11.2026; am 12.12.2026 nachgeprüft: alle hier offenen Issues sind auf GitHub noch offen. Grundlage sind die offenen Issues mit dem Label `type: bug`
im [Create-Issue-Tracker](https://github.com/Creators-of-Create/Create/issues), gefiltert auf 1.21.1.
Zielversion: **Create 6.0.10, Minecraft 1.21.1, NeoForge 21.1.x**.

**Vor jedem Fix prüfen** (wichtig, #8446 war schon behoben): Ist der Bug auf dem Branch `mc1.21.1/dev` (kommendes Create 6.0.11)
schon behoben? Dann nur fixen, wenn sich das Warten nicht lohnt, und den Mixin später wieder entfernen.

Legende: 🟥 Server-Stabilität oder Item-Verlust/Dupe · 🟧 Logikfehler im Spiel · 🟨 Komfort
Aufwand: S = Tag/Datapack oder ein kleiner Mixin, M = ein bis zwei Mixins mit etwas Logik, L = größerer Eingriff.

## Priorität 1: Server-Stabilität, Dupes und Item-Verlust

- [x] ~~🟥 **#8446 Spieler werden gekickt (`create:contraption_seat_mapping`, ConcurrentModificationException)**~~
  **In Create 6.0.10 schon behoben**, Issue ist nur nicht geschlossen: `ContraptionSeatMappingPacket` kopiert die Map jetzt mit `Map.copyOf`. Gemeldet wurde es für 6.0.4. Kein Fix nötig.
- [ ] 🟥 **#10826 Zug mit sitzendem Spieler durch ein Portal lässt den Server einfrieren** · L
  Ansatz: Dimensionswechsel des Zuges abfangen und sitzende Passagiere vorher absteigen lassen bzw. die Endlosschleife finden (Log aus dem Issue analysieren).
  https://github.com/Creators-of-Create/Create/issues/10826
- [ ] 🟥 **#10730 Speicherleck durch Funnels (Cobblestone-Farm)** · M
  Nachfolger von #7023. Ansatz: Heap-Dump mit einer Funnel-Farm aufnehmen, die wachsende Collection finden und dort aufräumen.
  https://github.com/Creators-of-Create/Create/issues/10730
- [x] 🟥 **#8082 Item-Dupe mit Factory Gauge und Repackager** · M (0.2.0, auch #8600 und #10482: Craft nur mit allen Zutaten, keine Pakete mit Anzahl 0)
  https://github.com/Creators-of-Create/Create/issues/8082
- [ ] 🟥 **#10117 Erstes Umsetzen eines Zuges mit dem Schraubenschlüssel löscht ein Item aus dem Inventar** · L (bestätigt)
  Im Code von `TrainRelocator`/`TrainRelocationPacket` keine direkte Ursache gefunden. Braucht Debugging im Spiel (Inventar vor/nach dem Umsetzen loggen).
  https://github.com/Creators-of-Create/Create/issues/10117
- [ ] 🟥 **#10516 Phantom-Überlastung (Stress) nach dem Neuladen der Welt** · M
  https://github.com/Creators-of-Create/Create/issues/10516
- [ ] 🟥 **#8469 Stock Link setzt sich zurück und bestellt doppelt** · M
  https://github.com/Creators-of-Create/Create/issues/8469

## Priorität 2: Logikfehler

### Threshold Switch (ein Cluster, gut zusammen zu fixen)
- [x] 🟧 **#7583** Setzt sich auf 1 Item/1 Stack zurück, wenn die Quelle fehlt; UI-Absturz ohne Quelle (bestätigt) · M
- [x] 🟧 **#7688** Zeigt bei nicht stapelbaren Items die falsche Maximalkapazität (bestätigt) · S
- [x] 🟧 **#9489** Einstellungen ändern sich dauerhaft, wenn der Container mit nicht stapelbaren Items gefüllt war · S
- [x] 🟧 **#9490** Modus „Stacks“ zählt 64er-Pakete statt echter Stacks · S
- [ ] 🟧 **#10779** Beachtet beim Filtern von Packages die ItemStack-Daten nicht · S
  Zurückgestellt: Ein Package im Filter wird in ganz Create bewusst zum Adressfilter (`PackageFilterItemStack`). Ein Fix nur für den Threshold Switch wäre eher ein neues Feature und würde Adressfilter dort kaputt machen.
  Erledigt (ungetestet): `ThresholdSwitchCapacityMixin` zählt jeden Slot immer mit voller Kapazität und im Modus „Stacks“ jedes Item als Anteil eines vollen Stacks. `client.ThresholdSwitchScreenMixin` überschreibt die Schwellwerte nicht mehr, solange kein Ziel-Inventar da ist. Offen bleibt #10779.
  Nebenwirkung: Im Modus „Items“ ist das Maximum jetzt immer Slots × 64, auch bei Schwertern. Wer volle Kisten mit nicht stapelbaren Items erkennen will, nimmt den Modus „Stacks“.

### Logistik (Frogport, Packager, Factory Gauge)
- [ ] 🟧 **#7680** Package dreht sich endlos, wenn ein Frogport voll ist, obwohl spätere frei wären · M
  Zurückgestellt: Der Ausweg über `ChainConveyorBlockEntity`-Routing (Routing-Tabelle kennt volle Frogports nicht) ist ein größerer Eingriff.
- [x] 🟧 **#7743** Frogport auf einem Packager schickt Packages mit eigener Adresse trotzdem los · S → `Issue7743FrogportOwnAddressMixin` (ungetestet). Ursache: `FrogportBlockEntity#tryPullingFrom` nimmt bei einem Packager ausdrücklich auch Packages mit eigener Adresse.
- [ ] 🟧 **#9869 / #9835** Packager entpackt Packages mit mehreren Items nicht auf Belts · M
- [ ] 🟧 **#8430** Factory Gauges verlieren Verbindungen, wenn sie Teil einer Contraption werden · L
- [ ] 🟧 **#10336** Factory Gauge akzeptiert keine Filter als Ziel-Item · M
  Zurückgestellt: eher ein Feature-Wunsch (Factory Gauge müsste Rezepte für Filter-Ziele auflösen).

### Bewegung und Kinetik
- [x] 🟧 **#8081** Gearbox wird von Sticky Mechanical Piston nicht zurückgezogen (bestätigt) · S → `StickyPistonGearboxMixin` (ungetestet)
- [x] 🟧 **#8087** Potato-Cannon-Projektile ignorieren die Schwerkraft nach oben (bestätigt) · S → `PotatoProjectileGravityMixin` (ungetestet). Ursache: seit MC 1.20.5 beschleunigt `AbstractHurtingProjectile` jedes Tick um `accelerationPower` = 0.1, mehr als Creates Schwerkraft von 0.05.
- [ ] 🟧 **#10788** Deployer leert ein Basin nicht, wenn er von der Seite kommt · S
  Im Code (`DeployerHandler`, `BasinBlock#useItemOn`) keine Ursache gefunden: Ray und Basin-Form passen. Braucht Debugging im Spiel.

### Schematics
- [x] 🟧 **#9174** Schematic-Rotation dreht die Filter von Brass Tunnels nicht mit · M → `fix/Issue9174BrassTunnelRotation` (Game-Test grün), über Creates `MovedBlockTransformerRegistries`, also ohne Mixin. Dreht Seiten, Klappen und Filter mit; hilft auch bei gedrehten Contraptions.
- [ ] 🟧 **#8749** Frogports verlieren Name, Ziel und Einstellungen beim Platzieren per Schematic · M
  Zurückgestellt: Frogports stehen nicht im Tag `create:safe_nbt`. Ein `SafeNbtWriter` für Adresse und Ziel wäre machbar, aber das Ziel (Position und Winkel auf der Kette) müsste bei gedrehten Schematics mitgedreht werden. Größer als gedacht, eher L.

## Priorität 3: Komfort und Kompatibilität

- [x] 🟨 **#10674** Controller Rail fehlt im Item-Tag `#minecraft:rails` · S
  Erledigt per Tag: `src/main/resources/data/minecraft/tags/item/rails.json`.
- [x] 🟨 **#10890** Copycat befüllen erhöht `Stats.ITEM_USED` nicht, daher füllen Auto-Refill-Mods die Hand nicht nach · S
  → `Issue10890CopycatItemUsedMixin` (Game-Test grün). Statt in das Lambda zu greifen, merkt sich der Mixin die Stackgröße am Anfang von `useItemOn` und `setPlacedBy` und vergibt den Stat, wenn sie gesunken ist.

## Version 0.4.0 (23.12.2026)

32 weitere Fixes, Liste in der [README](README.md) und im [CHANGELOG](CHANGELOG.md). Die Ursachen wurden im Create-Code belegt.

Weiter offen:
- #10730, #10117, #10826: keine Ursache im Code belegt.
- #8190: Der Fix für #10747 verhindert verschwundene Items beim Auspacken, ob das die gemeldete Ursache war, ist nicht belegt.
- #8761 mit Create 6.0.0 bis 6.0.5: Der Fix braucht Code, den es erst ab 6.0.6 gibt.
- #10067, #10615, #10814: noch nicht untersucht oder größerer Eingriff.
- #8734 (Redstone Link / Nixie Tube): bewusst nicht geändert, weil es bestehende Anlagen verändern würde.
- Ohne eigenen Verhaltenstest: Belt Funnel, Ejector-Position, Befüllen von Stacks, Smart Observer am Tank, Materialliste und alle reinen Client-Fixes.

## Version 0.5.0 (28.12.2026)

13 weitere Fixes, Liste in der [README](README.md) und im [CHANGELOG](CHANGELOG.md). Alle Fehler stecken auch noch im Entwicklungszweig von Create.

Untersucht, aber nicht geändert:
- #10912: Zwei Packager am selben Lager melden eine Lieferung doppelt. Dafür müssten sie sich untereinander absprechen, größerer Eingriff.
- #10624: Beim Löschen einer Stock-Keeper-Kategorie vertraut der Server dem Filter des Clients. Der Server weiß an dieser Stelle nicht, welcher Filter wirklich entfernt wurde.
- #10642 (Pulse Timer), #10863 (gedrehter Rotation Speed Controller), #10713: würden bestehende Anlagen verändern.
- #9850: Im Code von Create 6.0.10 speichert der Threshold Switch seine Werte für Schematics, keine Ursache gefunden.

## Bewusst nicht im Scope

- Schon als „fixed in next release“ markiert: #8454 (Pipe-Fenster auf macOS), #10255 (Dupe mit Sable). Andere dieser Fehler behebt die Mod seit 0.4.0 bis zum Erscheinen von Create 6.0.11 selbst.
- Treiber- oder modspezifische Rendering-Probleme, z. B. #7577 (Intel-iGPU).
- Bugs, die nur mit einer bestimmten Fremd-Mod auftreten (#8258, #9241, #10067, #10852), außer sie betreffen unseren Server.

## Arbeitsweise pro Bug

1. Bug in einer Testwelt mit nur Create nachstellen.
2. Ursache in den Create-Quellen (`mc1.21.1/dev`) finden.
3. Fix als Mixin unter `io.github.blaublue1303.createfixes.mixin` schreiben, eine Klasse pro Bug, Name mit Issue-Nummer (z. B. `Issue7688ThresholdSwitchMixin`).
4. Mixin in `createfixes.mixins.json` eintragen und in der README-Tabelle abhaken.
