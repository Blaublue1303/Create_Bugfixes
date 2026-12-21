# Changelog

> **AI disclosure:** This mod was made with the help of AI (Claude by Anthropic). Research, code, mixins and texts were largely written by the AI and are reviewed and published by Blaublue1303.

## 0.3.0
Made with the help of AI (Claude by Anthropic).

**Log**
- At server start one summary block lists every fix: active, switched off in the config, or disabled because the Create code it needs is missing or changed. The game keeps running either way. Lines with a disabled fix are logged as a warning.

**Config**
- `config/createfixes.properties` is rewritten at every start with an English and a German comment for each switch and its Create issue number. Your true/false values are kept. A value that is neither true nor false is logged and treated as true.

**Tests**
- New game test: every config key belongs to a fix that exists, and every fix has a config key.

**Docs**
- README table with the Create issues and the config key of every fix; a new section on the start-up summary.

## 0.2.0
Made with the help of AI (Claude by Anthropic).

**New fix**
- Re-Packager no longer duplicates or deletes items when it repacks an order with recipes, e.g. a Factory Gauge whose ingredients come from several Stock Links (Create #8082, #8600, #10482). A craft only starts when all its ingredients are there, and a recipe that cannot be crafted at all no longer produces a package out of nothing. Compatible with Big Create Auto Crafter.

**Compatibility**
- Works with every Create 6.0.x version from 6.0.0 to 6.0.10 (before: only 6.0.10). Each version is tested automatically.
- Accepts any NeoForge 21.1 version that Create accepts (before: 21.1.219 or newer).
- If a future Create update changes code that a fix needs, the game still starts: that fix switches itself off and the log names it (before: the game refused to start).

**Config**
- New file `config/createfixes.properties`: every fix can be switched off on its own (`threshold_switch=false` and so on). Restart needed.

**Other**
- Logo, link to the CurseForge page and English description in the mod list.
- Releases are uploaded to CurseForge automatically as "Release".

## 0.1.0
- Made with the help of AI (Claude by Anthropic)
- Threshold Switch: fixes Create #7583, #7688, #9489, #9490
- Sticky Mechanical Pistons pull Gearboxes back again (Create #8081)
- Potato Cannon projectiles obey gravity again (Create #8087)
- Controller Rail added to `#minecraft:rails` (Create #10674)
- A Frogport on top of a Packager no longer sends out packages addressed to itself (Create #7743)
- Rotating or mirroring a schematic (or a contraption) now rotates Brass Tunnel filters too (Create #9174)
- Filling a Copycat now counts as using the item, so auto-refill mods refill the hand (Create #10890)
