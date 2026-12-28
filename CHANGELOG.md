# Changelog

> **AI disclosure:** This mod was made with the help of AI (Claude by Anthropic). Research, code, mixins and texts were largely written by the AI and are reviewed and published by Blaublue1303.

## 0.5.0
Made with the help of AI (Claude by Anthropic).

13 new fixes. Each one has its own switch in `config/createfixes.properties`. Numbers are issues of Create.

**Duplication and item loss**
- Clicking a Chain Conveyor connection quickly no longer duplicates chains (#9302, #9765).
- Packages are no longer duplicated by moving a Postbox away from its station (#9799).
- Toolboxes always survive explosions with their contents (#10247).
- A Packager is saved even if its remembered stock cannot be written (#10408, #8135).
- Orders with the same item in several slots arrive complete when several Packagers have it (#10054).

**Machines and building**
- Factory Gauges can be added by clicking any side of an existing one (#10922).
- Fans blow past Drills and Pistons in every direction, not only in some (#10292, #9416).
- Deployers break Turtle Eggs one after the other, like players (#9381).
- Drilled ice turns into water even when the game rule doTileDrops is off (#10459).
- The Diving Helmet still gives air when you touch lava under water (#10289).

**Servers and Stock Keeper**
- The server checks what the wrench rotation menu may change (#10530).
- Ordering recipes from an endless stock no longer freezes the game (#10862).
- On servers, only addresses of nearby Clipboards are suggested (#10166).

Good to know: air that was blocked by the side of a Drill or an extended Piston in some directions now passes in all of them. If you use such a block to stop a fan, use a full block instead or set `fan_direction=false`.

## 0.4.0
Made with the help of AI (Claude by Anthropic).

32 new fixes. Each one has its own switch in `config/createfixes.properties`. Numbers are issues and pull requests of Create.

**Items no longer disappear**
- Items that do not fit when a Packager unpacks are dropped instead of deleted (#10747).
- A Packager no longer loses its package when another mod asks it for 0 items (#10426).
- Breaking a Frogport while it catches a package drops the package instead of deleting it (#9288).
- A full Millstone stops instead of grinding items into nothing (PR #10541).
- Mixing and packing recipes give empty buckets, bottles and bowls back (#7724).

**Logistics**
- Factory Gauges no longer order too much because stock is read as 0 for a moment or arrivals are counted twice (#9987, #10486).
- Toolboxes can be taken out of logistics systems again (equal toolboxes are recognised) (#8761).
- An empty Weighted Ejector accepts a whole stack and works with Brass Funnels (#8007, #7681).
- Weighted Ejectors work far away from the world centre (PR #10395).
- A belt funnel in front of a full vault stops the belt instead of letting items pass (PR #9891).
- Empty deny-list filters let everything through (PR #10843, PR #9294).
- Smart Observer: no crash when an observed tank or cauldron goes away, filled Shulker Boxes match filters (PR #10141, PR #10026).
- Stock Keeper window: server and client use the same menu (PR #10471).
- Package addresses are compared faster (less server load) (Create commit deb9ff3).

**Machines and tools**
- Two fans with different effects no longer reset each other's progress on belts and depots (#10761).
- Mechanical Ploughs no longer stop working after 1561 uses (#10669).
- Mechanical Drills no longer destroy experience orbs (#10587).
- Filling an item from a tank by hand asks for the amount of one item, not of the stack (PR #10351).
- Tree Fertilizer no longer drops the sapling as an extra item (PR #10742).
- A Desk Bell no longer stays pressed after a restart (PR #10151).
- The Cardboard Sword does not break (PR #10136).
- The spawner movement setting also covers Trial Spawners (PR #10456).

**Crashes and lag**
- No crash when an entity is exactly in the centre of a contraption block (#10218).
- No server error when a train is moved that no longer exists (PR #10721).
- No crash when picking an entity without an item near a Toolbox (#10809).
- No error when a Create key is not bound (#10209).
- Explosions ignore Super Glue (less lag) (#10834).

**Display**
- The train camera distance is reset when leaving a world (PR #10741).
- Schematic coordinates with spaces can be pasted (PR #10696).
- Worn Backtanks only shine when enchanted (PR #10165).
- The train display is drawn above the experience level (#9828).
- Material Checklist counts stacks with the real stack size (Create commit a2a71da).

**Compatibility**
- Every fix knows which Create versions (6.0.0 to 6.0.10) have the bug. Many of these bugs are already fixed in Create's development version; those fixes switch themselves off from Create 6.0.11 on. The start-up summary lists them as "not needed".
- If a fix cannot be applied at all, the game still starts and the log names the fix.

**Tests**
- New game tests for 22 of the new fixes, run against every Create 6.0.x release. The other fixes (mostly display) are only checked for being in place or were not tested in the game.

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
